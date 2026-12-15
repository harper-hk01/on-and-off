package client.view.main;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.ListDataEvent;
import javax.swing.event.ListDataListener;

import client.controller.ChatController;
import client.model.ChatModel;
import client.view.MainView;
import client.view.common.ListRenderer;
import dto.common.ChatRoomDTO;
import dto.common.RoomType;
import dto.common.UserDTO;

// 4. 메인 화면
public final class MainTabPanel extends JPanel implements ActionListener {
	private final MainView main;
	private final ChatController controller;
	private final ChatModel model;
	// 로그인 후 메인화면에서 창 아래쪽에 친구/일상/업무 탭 표시
	private final JTabbedPane tabs = new JTabbedPane(JTabbedPane.BOTTOM);
	// 메인화면 상단 메뉴 - 아이디 정보
	private final JMenuItem accountID;

	// 메인 화면 친구탭의 내 프로필
	private final JLabel myInfo = new JLabel("내 프로필");
	private final JLabel myStatus = new JLabel("상태 메시지");
	// 친구 수
	private final JLabel friendCount = new JLabel("친구 0");

	// 친구 추가 -friendId / 1:1대화 시작 - chatFriend
	private final JTextField friendId = new JTextField();
	private final JTextField chatFriendId = new JTextField();

	// 각 탭에서 사용자가 클릭하는 목록들
	private final JList<UserDTO> friends = new JList<>();
	private final JList<ChatRoomDTO> dailyList = new JList<>();
	private final JList<ChatRoomDTO> workList = new JList<>();

	// 전체 채팅방 중 각 탭에 표시할 방을 나누어 저장하여 표시
	private final DefaultListModel<ChatRoomDTO> dailyRooms = new DefaultListModel<>();
	private final DefaultListModel<ChatRoomDTO> workRooms = new DefaultListModel<>();

	public MainTabPanel(MainView main, ChatController controller, ChatModel model) {
		super(new BorderLayout());
		this.main = main;
		this.controller = controller;
		this.model = model;
		add(tabs, BorderLayout.CENTER);

		// 친구 탭
		JPanel friendTab = new JPanel(new BorderLayout());
		tabs.addTab("친구", friendTab);

		JPanel friendHeader = new JPanel(new GridLayout(0, 1, 2, 4));
		friendTab.add(friendHeader, BorderLayout.NORTH);
		friendHeader.add(myInfo);
		friendHeader.add(myStatus);

		JButton profileButton = new JButton("프로필 수정");
		friendHeader.add(profileButton);
		profileButton.setActionCommand("editProfile");
		profileButton.addActionListener(this);

		friendHeader.add(createIdActionRow(friendId, "추가할 친구 아이디", "친구 추가", "addFriend"));
		friendHeader.add(friendCount);

		JScrollPane friendScroll = new JScrollPane();
		friendTab.add(friendScroll, BorderLayout.CENTER);
		friendScroll.setViewportView(friends);

		// 일상 탭
		JPanel dailyTab = new JPanel(new BorderLayout());
		tabs.addTab("일상", dailyTab);

		dailyTab.add(createIdActionRow(chatFriendId, "대화할 친구 아이디", "대화하기", "openDirect"), BorderLayout.NORTH);

		JScrollPane dailyScroll = new JScrollPane();
		dailyTab.add(dailyScroll, BorderLayout.CENTER);
		dailyScroll.setViewportView(dailyList);

		// 업무 탭
		JPanel workTab = new JPanel(new BorderLayout());
		tabs.addTab("업무", workTab);

		JScrollPane workScroll = new JScrollPane();
		workTab.add(workScroll, BorderLayout.CENTER);
		workScroll.setViewportView(workList);

		JButton newRoomButton = new JButton("+ 업무방 만들기");
		workTab.add(newRoomButton, BorderLayout.SOUTH);
		newRoomButton.setActionCommand("showGroup");
		newRoomButton.addActionListener(this);

		// 세 탭에서 함께 사용하는 메뉴 바
		JMenuBar menuBar = new JMenuBar();
		add(menuBar, BorderLayout.NORTH);

		JMenu accountMenu = new JMenu("내 계정");
		menuBar.add(accountMenu);

		accountID = new JMenuItem("내 아이디");
		accountMenu.add(accountID);

		JMenu logoutMenu = new JMenu("로그아웃");
		menuBar.add(logoutMenu);

		JMenuItem logoutItem = new JMenuItem("로그아웃");
		logoutMenu.add(logoutItem);
		logoutItem.setActionCommand("logout");
		logoutItem.addActionListener(this);

		// 친구 목록은 챗 모델에 직접 연결
		friends.setModel(model.getFriends());
		// 화면 목록에 연결
		dailyList.setModel(dailyRooms);
		workList.setModel(workRooms);
		// 친구 목록과 두 대화방 목록에 공통 렌더러 연결
		ListRenderer renderer = new ListRenderer(model);
		friends.setCellRenderer(renderer);
		dailyList.setCellRenderer(renderer);
		workList.setCellRenderer(renderer);
		// 클릭 숫자 설정, 친구는 더블클릭, 방은 1번 클릭
		installListClick(friends, 2);
		installListClick(dailyList, 1);
		installListClick(workList, 1);

		// 모델 목록이 바뀌면(ListDataListener) 목록 갱신
		model.getFriends().addListDataListener(listChanges);
		model.getRooms().addListDataListener(listChanges);
		refreshLists();
	}

	@Override
	public void actionPerformed(ActionEvent event) {
		switch (event.getActionCommand()) {
		// 프로필 수정 화면
		case "editProfile":
			main.editProfile();
			break;

		// 친구 추가 요청
		case "addFriend":
			if (friendId.getText().isBlank()) {
				main.showMessage("친구 아이디를 입력해 주세요.");
				return;
			}
			controller.addFriend(friendId.getText().trim());
			friendId.setText("");
			break;

		// 일상 탭에 입력한 아이디로 1:1 대화방 열기 요청
		case "openDirect":
			if (chatFriendId.getText().isBlank()) {
				main.showMessage("친구 아이디를 입력해 주세요.");
				return;
			}
			controller.openRoom(chatFriendId.getText().trim());
			chatFriendId.setText("");
			break;

		// 업무방 만들기 화면 열기
		case "showGroup":
			main.showGroup();
			break;
		// 로그아웃
		case "logout":
			controller.logout();
			break;
		}
	}

	// 친구 추가와 1:1 대화 시작에 공통으로 쓰는 아이디 입력 행(배치와 Enter,클릭 연결이 동일해 공통 모듈화)
	private JPanel createIdActionRow(JTextField field, String hint, String buttonText, String command) {
		JPanel row = new JPanel(new BorderLayout());

		field.setToolTipText(hint);
		field.setActionCommand(command);
		field.addActionListener(this);
		row.add(field, BorderLayout.CENTER);

		JButton button = new JButton(buttonText);
		button.setActionCommand(command);
		button.addActionListener(this);
		row.add(button, BorderLayout.EAST);

		return row;
	}

	// 클릭 동작 등록
	private void installListClick(JList<?> list, int clickCount) {
		// 한 번에 한 개만 선택
		list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

		list.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent event) {
				if (!SwingUtilities.isLeftMouseButton(event) || event.getClickCount() != clickCount) {
					return;
				}
				int index = list.locationToIndex(event.getPoint());
				if (index < 0 || !list.getCellBounds(index, index).contains(event.getPoint())) {
					return;
				}
				Object value = list.getModel().getElementAt(index);
				if (value instanceof UserDTO user) {
					controller.openRoom(user.getLoginId());
				} else if (value instanceof ChatRoomDTO room) {
					controller.enterRoom(room.getRoomId());
				}
			}
		});
	}

	// 데이터 리스너(목록 갱신용)
	private final ListDataListener listChanges = new ListDataListener() {
		public void intervalAdded(ListDataEvent e) {
			refreshLists();
		}

		public void intervalRemoved(ListDataEvent e) {
			refreshLists();
		}

		public void contentsChanged(ListDataEvent e) {
			refreshLists();
		}
	};

	// 최신 데이터 목록을 메인화면에 반영
	private void refreshLists() {
		friendCount.setText("친구 " + model.getFriends().size());
		dailyRooms.clear();
		workRooms.clear();
		for (int i = 0; i < model.getRooms().size(); i++) {
			ChatRoomDTO room = model.getRooms().get(i);
			if (room.getRoomType() == RoomType.WORK) {
				workRooms.addElement(room);
			} else {
				dailyRooms.addElement(room);
			}
		}
	}

	public void refreshMyInfo() {
		UserDTO me = model.getMe();
		if (me == null) {
			myInfo.setText("");
			myStatus.setText("");
			return;
		}
		myInfo.setText("[" + me.getStatus() + "] " + me.getNickname());
		myStatus.setText(me.getStatusMessage());
		accountID.setText(me.getLoginId());
	}

	public void reset() {
		friendId.setText("");
		chatFriendId.setText("");
		tabs.setSelectedIndex(0);
	}

	public void selectWorkTab() {
		tabs.setSelectedIndex(2);
	}

	public void detach() {
		model.getFriends().removeListDataListener(listChanges);
		model.getRooms().removeListDataListener(listChanges);
	}
}
