package client.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import common.Command;
import common.Message;
import common.Protocol;


public class ServerConnection {

	private Socket socket;
	private BufferedReader in;
	private PrintWriter out; 
	private ServerListener listener;
	private Thread receiveThread;
	private boolean connected;

	public void setListener(ServerListener listener) {
		this.listener = listener;
	}

	public void connect(String host, int port) throws IOException { // 연결 실패는 불러온 곳(ChatClient)에서 처리
		socket = new Socket(host, port);
		in = new BufferedReader(new InputStreamReader(socket.getInputStream(), Protocol.CHARSET));
		out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), Protocol.CHARSET), true);
		setConnected(true);
		receiveLoop();

	}

	// 여러 스레드가 동시에 send해도 한 줄씩 섞이지 않게 synchronized (JSON sent)
	public synchronized void send(Command type, Object data) {
		out.println(new Message(type, data).toLine());
	}

	// 수신Thread 만들고 받은 문자열 처리 (JSON received)
	private void receiveLoop() {
		receiveThread = new Thread(() -> { //readLine()은 블로킹이라 UI가 멈추지 않도록 별도 스레드에서 수신
			try {
				String line; // JSON 문자열
				while ((line = in.readLine()) != null) { // readline 반복해서 빼내고, null = 서버가 연결을 닫음
					try {
						Message msg = Message.parse(line); // JSON 문자열을 Message(type + DTO)로 변환
						listener.onMessage(msg); // 변환한 Message를 리스너에 전달 - 여기부터 Controller가 처리
					} catch (RuntimeException e) {
						System.out.println("[수신 오류] 처리할 수 없는 메시지: " + line + " (" + e.getMessage() + ")");
					}
				}
			} catch (IOException e) {
				if (isConnected()) { // 내가 직접 끊은 경우는 오류 아니므로 출력 안 함
					e.printStackTrace();
				}
			} finally {
				setConnected(false);
				if (listener != null) {
					listener.onDisconnected();
				}
			}
		});

		receiveThread.start();

	}

	public void disconnect() {
		setConnected(false);
		try {
			socket.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	// connected 변수를 수신 스레드와 UI 스레드가 함께 접근하므로 동기화
	private synchronized void setConnected(boolean value) { // 쓰는 쪽 - UI 스레드 (EDT)에서 사용
		connected = value;
	}
	
	public synchronized boolean isConnected() { // 읽는 쪽 - 수신스레드 (receiveLoop에서 만든 스레드)에서 사용
		return connected;
	}

}