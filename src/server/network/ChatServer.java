package server.network;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

import common.Protocol;
import server.dao.FriendDAO;
import server.dao.MessageDAO;
import server.dao.RoomDAO;
import server.dao.UserDAO;
import server.exception.DAOException;
import server.service.ChatService;
import server.service.FriendService;
import server.service.MeetingService;
import server.service.RoomService;
import server.service.UserService;
import server.session.SessionRegistry;

/**
 * 서버 시작점. 객체를 조립하고, 접속이 올 때마다 그 사용자를 전담할 ClientHandler에 맡긴다.
 */

public class ChatServer {

	public static void main(String[] args) {

		// 1. 객체 생성과 조립 (다른 객체를 받는 쪽을 나중에 만든다)
		UserDAO userDAO = new UserDAO();
		FriendDAO friendDAO = new FriendDAO();
		RoomDAO roomDAO = new RoomDAO();
		MessageDAO messageDAO = new MessageDAO();
		SessionRegistry registry = new SessionRegistry();

		MeetingService meetingService = new MeetingService(roomDAO, userDAO, registry);
		UserService userService = new UserService(userDAO, friendDAO, registry);
		FriendService friendService = new FriendService(friendDAO, userDAO, registry);
		RoomService roomService = new RoomService(roomDAO, userDAO, messageDAO, meetingService, registry, friendDAO);
		ChatService chatService = new ChatService(messageDAO, roomDAO, userDAO, meetingService, registry);

		CommandDispatcher dispatcher = new CommandDispatcher(userService, friendService, chatService, roomService,
				meetingService);

		// 2. 시작 준비: 지난 서버가 비정상 종료되어 ONLINE으로 남은 회원을 모두 OFFLINE으로
		try {
			userService.resetAllOffline();
		} catch (DAOException e) { // 첫 DB 접근이라 여기서 실패하면 DB 연결 문제
			consoleLog("DB에 연결 실패: DB 서버 실행 여부와 db.properties 설정을 확인하세요.");
			return;
		}

		// 3. 회의 독려 감시 스레드 시작
		meetingService.startScheduler();

		// 4. 접속 대기 (서버가 꺼질 때까지 여기서 계속 돈다)
		acceptClients(dispatcher);
	}

	// ==== 포트를 열고 접속이 올 때마다 전담 ClientHandler 생성 ====
	private static void acceptClients(CommandDispatcher dispatcher) {
		// 서버가 끝날 때 ServerSocket이 자동으로 닫히도록 (socket은 ClientHandler가 닫으므로 넣지 않음)
		try (ServerSocket serverSocket = new ServerSocket(Protocol.PORT)) {
			consoleLog("서버 시작됨 IP: " + InetAddress.getLocalHost().getHostAddress() + " PORT:" + Protocol.PORT);

			while (true) {
				Socket socket = serverSocket.accept(); // 접속이 올 때까지 대기. 사용자 1명 전용 socket
				consoleLog("클라이언트 연결: " + socket.getInetAddress().getHostAddress());
				new ClientHandler(socket, dispatcher).start(); // 전담 스레드 시작 후 바로 다음 접속을 기다림
			}
		} catch (IOException e) {
			consoleLog("서버 소켓 오류로 종료합니다. 포트 " + Protocol.PORT + "가 이미 사용 중인지 확인하세요.");
			e.printStackTrace();
		}
	}

	// 서버 로그임을 알 수 있도록 [server]를 붙여 출력
	private static void consoleLog(String message) {
		System.out.println("[server] " + message);
	}

}
