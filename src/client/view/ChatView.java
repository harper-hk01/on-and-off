package client.view;

import java.awt.BorderLayout;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.event.ListDataEvent;
import javax.swing.event.ListDataListener;

import client.controller.ChatController;
import client.model.ChatModel;
import client.view.chat.ChatInputPanel;
import client.view.chat.MessageListPanel;
import client.view.chat.WorkRoomControlPanel;
import client.view.common.RoomDisplayHelper;
import dto.common.ChatRoomDTO;
import dto.common.MessageDTO;
import dto.common.RoomType;
import dto.common.UserDTO;

public class ChatView extends JFrame implements ActionListener {

	// 현재 채팅방 정보, 모델 컨트롤러
	private final long roomId;
	private final ChatController controller;
	private final ChatModel model;
	private final boolean isDaily; // 일상방이면 true, 업무방이면 false

	private final JLabel roomTitle = new JLabel("방 이름");
	private final JPanel noticePanel = new JPanel(new BorderLayout());
	private final JLabel noticeLabel = new JLabel("공지 없음");
	private final MessageListPanel messages;
	private final ChatInputPanel input;
	private final WorkRoomControlPanel work = new WorkRoomControlPanel(this);
	private Timer buzzTimer;

	// 버즈 끝나고 창 원래 위치로 되돌리기
	private Point originalLocation;
	private int shakeCount;

	private Boolean meetingActive;

	public ChatView(long roomId, ChatController controller, ChatModel model) {
		this.roomId = roomId;
		this.controller = controller;
		this.model = model;

		// 방 정보->방 종류, 제목 결정
		ChatRoomDTO room = model.getRoom(roomId);
		if (room == null) {
			throw new IllegalArgumentException("방 정보를 찾을 수 없습니다. " + roomId);
		}

		isDaily = room.getRoomType() == RoomType.DAILY;
		messages = new MessageListPanel(model);
		input = new ChatInputPanel(roomId, controller, model, isDaily);
		initializeUI();

		// 방 열었을때 모델 내용을 화면에 반영
		refreshHeader();
		showMessages(model.getMessages(roomId));
		showNotice(room.getPinnedMessage());
		setMeetingState(model.isMeetingActive(roomId));

		if (isDaily) {
			model.getFriends().addListDataListener(friendChanges);
		}

		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent event) {
				controller.closeChatView(roomId);
			}
		});
	}

	private void initializeUI() {
		setTitle("온앤오프 · 대화방");
		setSize(420, 570);
		setLocationByPlatform(true);

		// 채팅방 닫으면 자원 정리
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		JPanel content = new JPanel(new BorderLayout(4, 4));
		setContentPane(content);

		content.add(createHeaderPanel(), BorderLayout.NORTH);
		content.add(messages, BorderLayout.CENTER);

		JPanel footer = new JPanel(new BorderLayout());
		if (!isDaily) {
			footer.add(work, BorderLayout.NORTH);
		}
		footer.add(input, BorderLayout.SOUTH);
		content.add(footer, BorderLayout.SOUTH);
	}

	// 데이터 리스너
	private final ListDataListener friendChanges = new ListDataListener() {
		public void intervalAdded(ListDataEvent e) {
			refreshHeader();
		}

		public void intervalRemoved(ListDataEvent e) {
			refreshHeader();
		}

		public void contentsChanged(ListDataEvent e) {
			refreshHeader();
		}
	};

	// 상단에 방 이름과 업무방 공지를 표시
	private JPanel createHeaderPanel() {
		JPanel header = new JPanel(new BorderLayout());
		header.add(roomTitle, BorderLayout.NORTH);
		header.add(noticePanel, BorderLayout.SOUTH);
		noticePanel.add(noticeLabel, BorderLayout.CENTER);
		noticeLabel.setHorizontalAlignment(JLabel.CENTER);
		noticeLabel.setOpaque(true);
		noticeLabel.setBackground(new java.awt.Color(255, 243, 205));
		noticePanel.setVisible(!isDaily);
		return header;
	}

	private void refreshHeader() {
		ChatRoomDTO room = model.getRoom(roomId);
		if (room == null) {
			return;
		}

		UserDTO other = RoomDisplayHelper.peer(room, model);
		String title = RoomDisplayHelper.roomTitle(room, other);
		if (other != null) {
			title = "[" + other.getStatus() + "] " + title;
		} else if (room.getRoomType() == RoomType.WORK && room.getMembers() != null) {
			title += "   멤버 " + room.getMembers().size() + "명";
		}
		roomTitle.setText(title);
	}

	// 액션이벤트 처리
	@Override
	public void actionPerformed(ActionEvent event) {
		switch (event.getActionCommand()) {
		case "meeting":
			controller.toggleMeeting(roomId);
			break;
		case "pin":
			MessageDTO selected = messages.selectedMessage();
			if (selected == null) {
				JOptionPane.showMessageDialog(this, "공지로 설정할 메시지를 선택해 주세요.");
				return;
			}
			controller.setNotice(roomId, selected.getMessageId());
			break;
		case "unpin":
			controller.setNotice(roomId, null);
			break;
		}
	}

	public void showTyping(String loginId) {
		input.showTyping(loginId);
	}

	public void showMessages(List<MessageDTO> history) {
		messages.showMessages(history);
	}

	public void appendMessage(MessageDTO msg) {
		messages.appendMessage(msg);
		if (isDaily && model.getMe() != null && !model.getMe().getLoginId().equals(msg.getSenderId())) {
			showTyping(""); // 상대 메시지가 도착하면 입력 중 표시를 지운다.
		}
	}

	public void showSystemText(String text) {
		messages.showSystemText(text);
	}

	public void showNotice(MessageDTO msg) {
		if (!isDaily) {
			noticeLabel.setText(msg == null ? "공지 없음" : "공지   " + msg.getContent());
		}
	}

	public void setMeetingState(boolean active) {
		if (isDaily) {
			return;
		}

		if (meetingActive != null && meetingActive.booleanValue() != active) {
			String text = "회의 종료";
			if (active) {
				text = "회의 시작";
			}
			String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
			showSystemText("── " + text + " " + time + " ──");
		}

		meetingActive = active;
		work.setMeetingState(active);
	}

	public void showNudge() {
		if (isDaily) {
			return;
		}

		work.showNudge(model.getMe().getNickname());
		showBuzz();
	}

	public void showBuzz() {
		if (!isShowing()) {
			return;
		}
		if (buzzTimer == null) {
			buzzTimer = new Timer(45, new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					shakeCount++;
					if (shakeCount > 8) {
						buzzTimer.stop();
						setLocation(originalLocation);
						return;
					}
					int offset = 6;
					if (shakeCount % 2 == 0) {
						offset = -6;
					}
					setLocation(originalLocation.x + offset, originalLocation.y);
				}
			});
		}
		if (!buzzTimer.isRunning()) {
			originalLocation = getLocation();
		}
		shakeCount = 0;
		buzzTimer.restart();
	}

	@Override
	public void dispose() {
		input.stopTimer();
		work.stopTimer();
		if (buzzTimer != null) {
			buzzTimer.stop();
		}
		if (isDaily && model != null) {
			model.getFriends().removeListDataListener(friendChanges);
		}
		super.dispose();
	}
}
