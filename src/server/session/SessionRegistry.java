package server.session;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import common.Command;

/**
 * 접속 중인 사용자 명단(로그인 아이디 → 연결).
 * Service가 "이 아이디들에게 보내 줘"라고 부탁하면 각자의 연결을 찾아 보낸다.
 * 여러 스레드가 동시에 등록·해제하므로 ConcurrentHashMap을 쓴다.
 */

public class SessionRegistry {
	// private final 밖에서 명단을 직접 수정하거나 명단 자체가 다른 명단으로 교체되는 것을 막음
	private final ConcurrentHashMap<String, ClientSession> sessions = new ConcurrentHashMap<>();
	
	// 명단에 세션 등록. 이미 같은 아이디가 접속 중이면 등록하지 않고 false를 돌려줌
	public boolean register(String loginId, ClientSession session) {
		return sessions.putIfAbsent(loginId, session) == null;
	}
	// 명단에서 세션 제거. 아이디와 연결이 둘 다 맞을 때만 지워, 다른 연결을 실수로 지우지 않도록 함
	public void unregister(String loginId, ClientSession session) {
		sessions.remove(loginId, session);
	}
	// 지금 접속 중인지 명단에서 확인
	public boolean isOnline(String loginId) {
		return sessions.containsKey(loginId);
	}
	// 한 명에게 보내기. 접속 중이 아니면 아무것도 하지 않음
	public void sendTo(String loginId, Command type, Object data){
		ClientSession session = sessions.get(loginId);
		if ( session != null) {
			session.send(type,data);
		}
	}
	// 여러 명에게 보내기. 접속 중인 사람에게만 감
	public void sendToAll(List<String> loginIds, Command type, Object data) {
		for (String loginId : loginIds) {
			sendTo(loginId, type, data);
		}
	}
}