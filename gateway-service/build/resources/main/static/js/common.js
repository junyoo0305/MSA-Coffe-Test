// js/common.js

/* -------------------------------
   모달 표기 공통 함수 (Bootstrap 5 필요)
--------------------------------*/
function showModal(title, message, showLoginBtn = true) {
    const modalEl = document.getElementById("loginModal");
    // 모달 HTML이 없는 페이지에서는 에러 방지
    if (!modalEl) {
        alert(message); // 모달이 없으면 그냥 alert로 대체
        if (showLoginBtn) window.location.href = "/login";
        return;
    }

    document.getElementById("loginModalLabel").textContent = title;
    document.getElementById("modalMessage").textContent = message;

    const loginBtn = document.getElementById("goToLogin");
    if (showLoginBtn) {
        loginBtn.classList.remove("d-none");
        // 이벤트 리스너 중복 등록 방지를 위해 기존 리스너 제거 후 추가
        const newLoginBtn = loginBtn.cloneNode(true);
        loginBtn.parentNode.replaceChild(newLoginBtn, loginBtn);
        newLoginBtn.addEventListener("click", () => window.location.href = "/login");
    } else {
        if(loginBtn) loginBtn.classList.add("d-none");
    }

    const modal = bootstrap.Modal.getOrCreateInstance(modalEl);
    modal.show();
}

/* -------------------------------
   1. 로그인 상태 확인 및 네비바 업데이트
--------------------------------*/
function updateNavbar() {
    const token = localStorage.getItem('token');
    const username = localStorage.getItem('username');
    const role = localStorage.getItem('role');

    const loginNav = document.getElementById('loginNav');
    const registerNav = document.getElementById('registerNav');
    const userNav = document.getElementById('userNav');
    const logoutNav = document.getElementById('logoutNav');
    const usernameDisplay = document.getElementById('usernameDisplay');

    // ★ 추가된 부분: 비밀번호 변경 메뉴 요소 가져오기
    const changePasswordNav = document.getElementById('changePasswordNav');

    if (!loginNav) return; // 네비바가 없는 페이지 스킵

    if (token && username) {
        // 로그인 상태
        loginNav.classList.add('d-none');
        registerNav.classList.add('d-none');
        userNav.classList.remove('d-none');
        logoutNav.classList.remove('d-none');

        // ★ 추가된 부분: 로그인 시 비밀번호 변경 메뉴 보이기
        if (changePasswordNav) {
            changePasswordNav.classList.remove('d-none');
        }

        if(usernameDisplay) {
            usernameDisplay.textContent = `${username} (${role === 'ADMIN' ? '관리자' : '회원'})님`;
        }
    } else {
        // 비로그인 상태
        loginNav.classList.remove('d-none');
        registerNav.classList.remove('d-none');
        userNav.classList.add('d-none');
        logoutNav.classList.add('d-none');

        // ★ 추가된 부분: 비로그인 시 비밀번호 변경 메뉴 숨기기
        if (changePasswordNav) {
            changePasswordNav.classList.add('d-none');
        }
    }
}

/* -------------------------------
   2. 권한 체크 및 페이지 이동 함수 (모달 사용)
--------------------------------*/
function checkAccessAndMove(targetUrl, requiredRole) {
    const token = localStorage.getItem('token');
    const role = localStorage.getItem('role');

    // 1) 비로그인 상태 체크
    if (!token) {
        showModal("로그인 필요", "로그인이 필요한 서비스입니다. 이동하시겠습니까?", true);
        return;
    }

    // 2) 관리자 전용 페이지 체크
    if (requiredRole === 'ADMIN' && role !== 'ADMIN') {
        showModal("접근 불가", "관리자 권한이 필요합니다.", false);
        return;
    }

    // 3) 권한 통과 시 페이지 이동
    window.location.href = targetUrl;
}

/* -------------------------------
   3. 이벤트 리스너 등록 (페이지 로드 시 실행)
--------------------------------*/
document.addEventListener('DOMContentLoaded', () => {
    updateNavbar(); // 네비바 상태 업데이트

    // --- [관리자 전용 메뉴] 클릭 이벤트 ---
    const adminLinks = ['menuLink', 'stockLink', 'dashLink', 'customerLink'];
    adminLinks.forEach(id => {
        const el = document.getElementById(id);
        if (el) {
            el.addEventListener('click', (e) => {
                e.preventDefault();
                checkAccessAndMove(el.getAttribute('href'), 'ADMIN');
            });
        }
    });

    // --- [회원 공용 메뉴] 클릭 이벤트 ---
    const userLinks = ['orderLink', 'listLink'];
    userLinks.forEach(id => {
        const el = document.getElementById(id);
        if (el) {
            el.addEventListener('click', (e) => {
                e.preventDefault();
                checkAccessAndMove(el.getAttribute('href'), 'USER');
            });
        }
    });

    // --- [메인 페이지 Hero 섹션 주문 버튼] ---
    const heroOrderBtn = document.getElementById("heroOrderBtn");
    if (heroOrderBtn) {
        heroOrderBtn.addEventListener("click", (e) => {
            e.preventDefault();
            checkAccessAndMove(el.getAttribute('href'), 'USER');
        });
    }

    // --- [비밀번호 변경 모달 관련 이벤트] ---
    const changePasswordModalEl = document.getElementById('changePasswordModal');
    if (changePasswordModalEl) {
        // 1) 모달이 열릴 때 사용자명 자동 입력 및 필드 초기화
        changePasswordModalEl.addEventListener('show.bs.modal', () => {
            const username = localStorage.getItem('username');
            document.getElementById('cpUsername').value = username || '';
            document.getElementById('cpOldPassword').value = '';
            document.getElementById('cpNewPassword').value = '';
        });

        // 2) '변경하기' 버튼 클릭 시 서버 요청 (changepassword.html의 로직을 여기로 통합)
        const btnChangePassword = document.getElementById('btnChangePassword');
        btnChangePassword.addEventListener('click', async () => {
            const username = document.getElementById('cpUsername').value;
            const oldPassword = document.getElementById('cpOldPassword').value;
            const newPassword = document.getElementById('cpNewPassword').value;

            if (!oldPassword || !newPassword) {
                alert("모든 필드를 입력해주세요.");
                return;
            }

            const requestData = { username, oldPassword, newPassword };

            try {
                const response = await fetch('/api/auth/changepassword', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'Authorization': `Bearer ${localStorage.getItem('token')}` // 토큰 포함
                    },
                    body: JSON.stringify(requestData)
                });

                const message = await response.text();

                if (response.ok) {
                    alert(message); // "비밀번호가 성공적으로 변경되었습니다."
                    // 성공 시 모달만 닫음 (Bootstrap 5 방식)
                    const modal = bootstrap.Modal.getInstance(changePasswordModalEl);
                    modal.hide();
                } else {
                    alert(`비밀번호 변경 실패: ${message}`);
                }
            } catch (error) {
                console.error('Error:', error);
                alert('비밀번호 변경 중 오류가 발생했습니다.');
            }
        });
    }

    // --- [로그아웃] 클릭 이벤트 ---
    const logoutBtn = document.getElementById('logoutBtn');
    if (logoutBtn) {
        logoutBtn.addEventListener('click', async (e) => { // async 추가
            e.preventDefault();

            // 서버 로그아웃 API 호출 (쿠키 삭제용)
            try {
                await fetch('/api/auth/logout', {
                    method: 'POST',
                    credentials: 'include' // 쿠키 전송
                });
            } catch (err) {
                console.error("로그아웃 API 호출 실패:", err);
            }

            // localStorage 정보 삭제 (기존 코드)
            localStorage.removeItem("token");
            localStorage.removeItem("username");
            localStorage.removeItem("role");

            alert('로그아웃되었습니다.');
            window.location.href = '/';
        });
    }
});