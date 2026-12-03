package server.service;

import dto.common.UserDTO;

/**
 * 로그인 성공 결과를 UserService가 CommandDispatcher에 돌려줄 때 쓰는 서버 내부용 묶음.
 * userId(DB 번호)는 서버 안에서만 쓰고 클라이언트로 보내지 않는다. 클라이언트에는 UserDTO만 간다.
 */

public class LoginInfo {
	private final long userId; // DB의 회원 번호 (ClientHandler가 기억)
	private final UserDTO user; // 클라이언트에 보낼 내 정보 (LOGIN_RESULT.me)
	
	public LoginInfo(long userId, UserDTO user) {
		this.userId = userId;
		this.user = user;
	}
	
	public long getUserId() { return userId; }
	public UserDTO getUser() { return user; }
}
