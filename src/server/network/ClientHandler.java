package server.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketException;

import common.Command;
import common.Message;
import common.Protocol;
import dto.response.ErrorDTO;
import server.session.ClientSession;

/**
 * 사용자 1명을 전담하는 Thread.
 * 한 줄씩 읽어 Message로 바꾼 뒤 Dispatcher에 넘기고, 결과·알림을 보낸다.
 * Service에는 ClientSession(send만 있는 인터페이스)으로 보여서, Service는 소켓을 모른다.
 */

public class ClientHandler extends Thread implements ClientSession {
	private Socket socket = null;
	private BufferedReader in = null;
	private PrintWriter out = null;
	private CommandDispatcher dispatcher = null;
	private long userId = 0; // DB의 회원 번호. 로그인 전에는 0
	private String loginId = null; // 로그인 아이디. 로그인 전에는 null

	public ClientHandler(Socket socket, CommandDispatcher dispatcher) {
		super("client-" + socket.getInetAddress().getHostAddress()); // 로그에 보일 Thread 이름 (로그인 전에는 IP)
		this.socket = socket;
		this.dispatcher = dispatcher;
	}

	@Override
	public void run() {
		log("접속");
		try {
			in = new BufferedReader(new InputStreamReader(socket.getInputStream(), Protocol.CHARSET));
			out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), Protocol.CHARSET), true); // true: println마다 바로 전송

			String line;

			while (true) {
				line = in.readLine(); // 한 줄 올 때까지 대기

				if (line == null) { // 클라이언트가 정상적으로 연결을 닫음
					log("클라이언트로부터 연결 끊김 (EOF)");
					break;
				}

				Message msg;
				
				try {
					msg = Message.parse(line);
				} catch (IllegalArgumentException e) { // 형식이 잘못된 줄은 ERROR로 답하고 연결은 유지
					log("형식 오류 " + e.getMessage());
					send(Command.ERROR, new ErrorDTO(null, "잘못된 메시지 형식입니다."));
					continue;
				}

				log("변환 성공: " + msg); // 명령어 이름만 출력 (Message.toString이 data를 빼서 비밀번호가 찍히지 않음)
				dispatcher.dispatch(this, msg);

			}
		} catch (SocketException e) { // 창을 강제로 닫는 등 연결이 갑자기 끊김
			log("클라이언트 연결 종료 (" + e.getMessage() + ")");
		} catch (IOException e) {
			e.printStackTrace();
		} finally { // 어떻게 끊기든 로그아웃(OFFLINE 처리)과 소켓 정리 
			dispatcher.disconnect(this);
			close();
			log("종료");
		}
	}

	// 모든 S→C 메시지 전송. 다른 사람의 스레드도 이 사용자에게 알림을 보낼 수 있어서, 한 줄이 섞이지 않도록 동기화
	@Override
	public synchronized void send(Command type, Object data) {
		out.println(new Message(type, data).toLine());
	}

	public void setLoginUser(long userId, String loginId) { // 로그인 성공 후 핸들러에 이름표 붙이기 (이 연결이 누구의 것인지 기억)
		this.userId = userId; // DB의 회원 번호
		this.loginId = loginId; // 로그인 아이디
		setName("client-" + loginId); // 로그인 후부터 로그에 아이디 표시
	}

	public void clearLoginUser() { // 로그아웃 후 연결은 유지하고 로그인 정보 지우기
		this.userId = 0;
		this.loginId = null;
	}

	public boolean isLoggedIn() {
		return userId != 0;
	}

	public long getUserId() {
		return userId;
	}

	public String getLoginId() {
		return loginId;
	}

	// 소켓 닫기
	private void close() {
		try {
			socket.close();
		} catch (IOException e) {
			// 이미 닫혔으면 무시
		}
	}
	
	// 어느 사용자의 스레드인지 보이도록 Thread 이름 붙여서 출력 
	private void log(String message) {
		System.out.println("[" + getName() + "] " + message);
	}

}