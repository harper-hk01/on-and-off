package client.view.chat;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import client.controller.ChatController;
import client.model.ChatModel;
import client.view.common.RoomDisplayHelper;
import dto.common.ChatRoomDTO;
import dto.common.UserDTO;

// 메시지 입력, 전송, 버즈 및 입력 중 표시
public final class ChatInputPanel extends JPanel {
	private final long roomId;
	private final ChatController controller;
	private final ChatModel model;
	private final boolean isDaily;
	private final JTextField input = new JTextField();
	private final JLabel typingLabel = new JLabel("입력 중 표시");
	private final JButton buzzButton = new JButton("버즈");
	private Timer typingTimer;
	private long lastTypingTime;

	public ChatInputPanel(long roomId, ChatController controller, ChatModel model, boolean isDaily) {
		super(new BorderLayout());
		this.roomId = roomId;
		this.controller = controller;
		this.model = model;
		this.isDaily = isDaily;
		if (isDaily) {
			typingLabel.setText(" ");
			add(typingLabel, BorderLayout.NORTH);
			installTypingListener();
		}
		// 모드 공통 입력 영역 : 메세지 입력칸 오른쪽에 전송/버즈
		JPanel inputPanel = new JPanel(new BorderLayout(4, 4));
		add(inputPanel, BorderLayout.SOUTH);
		inputPanel.add(input, BorderLayout.CENTER);

		JPanel sendButtons = new JPanel(new GridLayout(2, 1));
		inputPanel.add(sendButtons, BorderLayout.EAST);

		JButton sendButton = new JButton("전송");
		sendButtons.add(sendButton);

		// 버즈는 공통 영역에 배치하되 활성은 일상방에서만
		sendButtons.add(buzzButton);

		buzzButton.setEnabled(isDaily);
		input.addActionListener(event -> send());
		sendButton.addActionListener(event -> send());
		buzzButton.addActionListener(event -> controller.buzz(roomId));
	}

	private void send() {
		String text = input.getText();
		if (!text.isBlank()) {
			controller.sendMessage(roomId, text);
			input.setText("");
			lastTypingTime = 0;
			input.requestFocusInWindow();
		}
	}

	private void installTypingListener() {
		input.getDocument().addDocumentListener(new DocumentListener() {
			public void insertUpdate(DocumentEvent e) {
				notifyTyping();
			}

			public void removeUpdate(DocumentEvent e) {
				notifyTyping();
			}

			public void changedUpdate(DocumentEvent e) {
			}
		});
	}

	private void notifyTyping() {
		if (input.getText().isBlank()) {
			return;
		}
		long now = System.nanoTime();
		if (lastTypingTime == 0 || now - lastTypingTime >= 750_000_000L) {
			controller.typing(roomId);
			lastTypingTime = now;
		}
	}

	public void showTyping(String loginId) {
		if (!isDaily) {
			return;
		}

		if (typingTimer != null) {
			typingTimer.stop();
		}
		typingLabel.setText(" ");

		if (loginId == null || loginId.isBlank()) {
			return;
		}
		if (model.getMe() != null && loginId.equals(model.getMe().getLoginId())) {
			return;
		}

		String name = loginId;
		ChatRoomDTO room = model.getRoom(roomId);
		if (room != null) {
			UserDTO other = RoomDisplayHelper.peer(room, model);
			if (other != null && loginId.equals(other.getLoginId())) {
				name = other.getNickname();
			}
		}
		typingLabel.setText(name + " 님이 입력 중…");

		if (typingTimer == null) {
			typingTimer = new Timer(2200, new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					typingLabel.setText(" ");
				}
			});
			typingTimer.setRepeats(false);
		}
		typingTimer.restart();
	}

	public void stopTimer() {
		if (typingTimer != null) {
			typingTimer.stop();
		}
	}
}
