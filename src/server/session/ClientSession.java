package server.session;

import common.Command;

/**
 * 접속한 사용자 한 명의 연결. 실제 객체는 ClientHandler다.
 * Service와 SessionRegistry는 이 인터페이스만 알아서, 소켓이나 스레드를 몰라도 메시지를 보낼 수 있다.
 */

public interface ClientSession {
	void send(Command type, Object data); // 사용자에게 메시지 한 줄 보내기
}
