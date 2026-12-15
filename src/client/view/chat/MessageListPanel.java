package client.view.chat;

import java.awt.BorderLayout;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

import client.model.ChatModel;
import dto.common.MessageDTO;

// 메시지 목록과 공지로 선택한 메시지 관리
public final class MessageListPanel extends JPanel {
	private final ChatModel model;
	// 중앙 - 대화 영역
	// lines에 행 추가하면 messageList에 표시
	private final JList<ChatLine> messageList = new JList<>();
	private final DefaultListModel<ChatLine> lines = new DefaultListModel<>();

	public MessageListPanel(ChatModel model) {
		super(new BorderLayout());
		this.model = model;
		messageList.setModel(lines);
		messageList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		add(new JScrollPane(messageList), BorderLayout.CENTER);
	}

	public MessageDTO selectedMessage() {
		ChatLine selected = messageList.getSelectedValue();
		return selected == null ? null : selected.message;
	}

	// 메시지는 원본 DTO를 보관해야 선택한 메시지의 번호로 공지를 설정할 수 있다.
	private static class ChatLine {
		private final MessageDTO message;
		private final String text;

		ChatLine(MessageDTO message, String text) {
			this.message = message;
			this.text = text;
		}

		@Override
		public String toString() {
			return text;
		}
	}

	private ChatLine messageLine(MessageDTO msg) {
		String sender = msg.getSenderNickname();
		if (model.getMe() != null && model.getMe().getLoginId().equals(msg.getSenderId())) {
			sender = "나";
		}

		String time = msg.getSentAt();
		if (time == null) {
			time = "";
		} else if (time.length() >= 16) {
			time = time.substring(11, 16);
		}
		return new ChatLine(msg, "[" + sender + "] " + msg.getContent() + "   " + time);
	}

	public void showMessages(List<MessageDTO> history) {
		lines.clear();
		for (MessageDTO msg : history) {
			lines.addElement(messageLine(msg));
		}
		scrollToLast();
	}

	public void appendMessage(MessageDTO msg) {
		lines.addElement(messageLine(msg));
		scrollToLast();
	}

	public void showSystemText(String text) {
		lines.addElement(new ChatLine(null, text));
		scrollToLast();
	}

	private void scrollToLast() {
		if (!lines.isEmpty()) {
			messageList.ensureIndexIsVisible(lines.size() - 1);
		}
	}

}
