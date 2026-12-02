package server.service;

import java.util.List;

import common.Command;
import common.Protocol;
import dto.common.Status;
import dto.request.IdCheckRequest;
import dto.request.JoinRequest;
import dto.request.LoginRequest;
import dto.response.IdCheckResult;
import dto.response.JoinResult;
import dto.response.StatusNoti;
import server.dao.FriendDAO;
import server.dao.UserDAO;
import server.exception.DAOException;
import server.exception.ServiceException;
import server.session.ClientSession;
import server.session.SessionRegistry;

/**
 * 회원가입, 로그인·로그아웃, 아이디 중복 확인을 맡는다.
 * 실패는 ServiceException으로 던지고,
 * CommandDispatcher가 _RESULT(success:false)로,
 * _RESULT가 없으면 ERROR로 바꿔 보낸다
 */

public class UserService {
	private final UserDAO userDAO;
	private final FriendDAO friendDAO;
	private final SessionRegistry registry;

	public UserService(UserDAO userDAO, FriendDAO friendDAO, SessionRegistry registry) {
		this.userDAO = userDAO;
		this.friendDAO = friendDAO;
		this.registry = registry;
	}
	// 아이디 중복 확인. 형식이 틀리면 예외, 중복이면 success:false (중복은 실패가 아니라 정상적인 답)
	public IdCheckResult checkId(IdCheckRequest req) {
		String loginId = req.getLoginId();

		validateLoginId(loginId);

		boolean available = userDAO.countByLoginId(loginId) == 0;

		if (available) {
			return new IdCheckResult(true, "사용 가능한 아이디입니다.");
		}

		return new IdCheckResult(false, "이미 사용 중인 아이디입니다.");

	}
	// 회원가입. 입력값을 다시 검사하고 저장. 화면 검사를 거치지 않은 요청도 막기 위해서
	public JoinResult join(JoinRequest req) {
		String loginId = req.getLoginId();

		validateLoginId(loginId);
		validatePassword(req.getPassword());
		validateNickname(req.getNickname());

		if (userDAO.countByLoginId(loginId) > 0) {
			throw new ServiceException("이미 사용 중인 아이디입니다.");
		}

		try {
			userDAO.insert(loginId, req.getPassword(), req.getNickname()); // DB에 정보 저장
		} catch (DAOException e) { // 확인과 저장 사이 누가 먼저 가입한 경우 DB가 막음
			if (e.isDuplicateKey()) {
				throw new ServiceException("이미 사용 중인 아이디입니다.");
			}
			throw e; // 그 밖의 DB 오류는 dispatcher로
		}

		return new JoinResult(true, "환영합니다! 가입이 완료되었습니다.");

	}
	// 로그인. 비밀번호 확인 → 명단 등록 → ONLINE 저장 → 친구들에게 알림 순서로 처리
	public LoginInfo login(LoginRequest req, ClientSession session) {

		validateLoginId(req.getLoginId());
		// 비밀번호 확인
		String saved = userDAO.findPassword(req.getLoginId());
		if (saved == null || !saved.equals(req.getPassword())) {
			// 아이디 존재 여부를 알려 주지 않기 위해 아이디가 없는지 비밀번호가 틀렸는지 구분하지 않음
			throw new ServiceException("아이디 또는 비밀번호가 틀렸습니다.");
		}

		// 명단 등록
		if (!registry.register(req.getLoginId(), session)) {
			throw new ServiceException("이미 접속 중인 아이디입니다.");
		}

		// 명단 등록 뒤 단계에서 실패하면 명단에서 다시 빼서, 접속 중으로 남지 않게 함
		try {
			// 상태를 ONLINE 으로 바꾸기
			long me = userDAO.findUserId(req.getLoginId());
			userDAO.updateStatus(me, Status.ONLINE);

			// 친구들에게 로그인 알림 보내기
			notifyFriends(me, req.getLoginId(), Status.ONLINE);

			return new LoginInfo(me, userDAO.findById(me));
		} catch (RuntimeException e) {
			registry.unregister(req.getLoginId(), session); // 로그인 실패 → 명단 정리
			throw e; // 오류는 그대로 dispatcher로
		}

	}

	// 로그아웃·연결 종료 공통 처리. 명단 해제 → OFFLINE 저장 → 친구들에게 알림
	public void logout(long me, String loginId, ClientSession session) {
		registry.unregister(loginId, session); // 명단 해제
		userDAO.updateStatus(me, Status.OFFLINE); // 상태를 OFFLINE 으로 바꾸기
		notifyFriends(me, loginId, Status.OFFLINE); // 친구들에게 로그아웃 알림 보내기
	}
	// 서버 시작 시 한 번. 지난번 비정상 종료로 ONLINE이 남은 회원을 정리
	public void resetAllOffline() {
		userDAO.updateAllStatus(Status.OFFLINE);
	}

	private void validateLoginId(String loginId) {
		if (loginId == null || loginId.isBlank()) {
			throw new ServiceException("아이디를 입력하세요.");
		}

		if (loginId.length() > Protocol.MAX_LOGIN_ID) {
			throw new ServiceException("아이디는 " + Protocol.MAX_LOGIN_ID + "자 이하로 입력하세요.");
		}

		if (!loginId.matches(Protocol.LOGIN_ID_PATTERN)) {
			throw new ServiceException("아이디는 영문 소문자와 숫자만 쓸 수 있습니다.");
		}
	}

	private void validatePassword(String password) {
		if (password == null || password.isBlank()) {
			throw new ServiceException("비밀번호를 입력하세요.");
		}

		if (password.length() > Protocol.MAX_PASSWORD) {
			throw new ServiceException("비밀번호는 " + Protocol.MAX_PASSWORD + "자 이하로 입력하세요.");
		}

		if (!password.matches(Protocol.PASSWORD_PATTERN)) {
			throw new ServiceException("비밀번호는 숫자만 쓸 수 있습니다.");
		}
	}

	private void validateNickname(String nickname) {
		if (nickname == null || nickname.isBlank()) {
			throw new ServiceException("닉네임을 입력하세요.");
		}

		if (nickname.length() > Protocol.MAX_NICKNAME) {
			throw new ServiceException("닉네임은 " + Protocol.MAX_NICKNAME + "자 이하로 입력하세요.");
		}

	}
	// 친구들에게 내 상태 변경(STATUS_NOTI)을 알림. 접속 중인 친구에게만 감
	private void notifyFriends(long me, String loginId, Status status) {
		List<String> friends = friendDAO.findFriendLoginIds(me);
		registry.sendToAll(friends, Command.STATUS_NOTI, new StatusNoti(loginId, status));
	}

}
