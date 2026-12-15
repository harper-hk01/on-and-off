package client.view.main;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import client.controller.ChatController;
import client.model.ChatModel;
import client.view.MainView;
import client.view.common.ListRenderer;
import dto.common.UserDTO;
import common.Protocol;

// 6. 업무방 생성 화면
public final class GroupPanel extends JPanel implements ActionListener {
	private final MainView main;
	private final ChatController controller;
	private final ChatModel model;
	// 업무방 생성에서 방이름/초대할 사람 아이디 입력값
	private final JTextField groupName = new JTextField();
	private final JTextField memberId = new JTextField();
	private final JList<UserDTO> inviteFriendList = new JList<>();
	// 추가한 아이디 members에 저장하고 memberlist에 표시
	private final DefaultListModel<String> members = new DefaultListModel<>();
	private final JList<String> memberList = new JList<>();

	public GroupPanel(MainView main, ChatController controller, ChatModel model) {
		super(new BorderLayout());
		this.main = main;
		this.controller = controller;
		this.model = model;
		// 방 이름
		JPanel groupForm = new JPanel(new GridLayout(0, 1, 4, 6));
		add(groupForm, BorderLayout.NORTH);
		groupForm.add(new JLabel("방 이름"));
		groupForm.add(groupName);

		// 아이디 입력칸 | 추가 버튼
		groupForm.add(new JLabel("친구 아이디를 입력하거나 아래 목록에서 선택하세요"));

		JPanel memberRow = new JPanel(new BorderLayout());
		groupForm.add(memberRow);
		memberRow.add(memberId, BorderLayout.CENTER);
		memberId.setActionCommand("addMember");
		memberId.addActionListener(this);

		JButton addButton = new JButton("추가");
		memberRow.add(addButton, BorderLayout.EAST);
		addButton.setActionCommand("addMember");
		addButton.addActionListener(this);

		// 흰 영역 위쪽: 추가된 아이디 목록
		JPanel listsPanel = new JPanel(new BorderLayout(0, 6));
		add(listsPanel, BorderLayout.CENTER);

		JPanel invitedPanel = new JPanel(new BorderLayout());
		listsPanel.add(invitedPanel, BorderLayout.NORTH);
		invitedPanel.add(new JLabel("추가된 아이디"), BorderLayout.NORTH);
		memberList.setVisibleRowCount(3);
		invitedPanel.add(new JScrollPane(memberList), BorderLayout.CENTER);

		// 흰 영역 아래쪽: 기본 친구 탭과 같은 내용의 친구 목록
		JPanel friendPanel = new JPanel(new BorderLayout());
		listsPanel.add(friendPanel, BorderLayout.CENTER);
		friendPanel.add(new JLabel("친구 목록"), BorderLayout.NORTH);
		friendPanel.add(new JScrollPane(inviteFriendList), BorderLayout.CENTER);

		// 친구를 선택하면 해당 친구의 아이디를 입력칸에 표시
		inviteFriendList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		inviteFriendList.addListSelectionListener(e -> {
			if (e.getValueIsAdjusting()) {
				return;
			}

			UserDTO friend = inviteFriendList.getSelectedValue();
			if (friend != null) {
				memberId.setText(friend.getLoginId());
			}
		});

		// 하단 버튼
		JPanel groupButtons = new JPanel();
		add(groupButtons, BorderLayout.SOUTH);

		JButton removeButton = new JButton("선택 멤버 삭제");
		groupButtons.add(removeButton);
		removeButton.setActionCommand("removeMember");
		removeButton.addActionListener(this);

		JButton createButton = new JButton("만들기");
		groupButtons.add(createButton);
		createButton.setActionCommand("createRoom");
		createButton.addActionListener(this);

		JButton groupBack = new JButton("돌아가기");
		groupButtons.add(groupBack);
		groupBack.setActionCommand("showMain");
		groupBack.addActionListener(this);

		inviteFriendList.setModel(model.getFriends());
		inviteFriendList.setCellRenderer(new ListRenderer(model));
		memberList.setModel(members);
	}

	@Override
	public void actionPerformed(ActionEvent event) {
		switch (event.getActionCommand()) {
		// 메인화면 페이지 표시
		case "showMain":
			main.showMain();
			break;

		// 입력한 아이디 또는 친구 목록에서 선택한 아이디 추가
		case "addMember":
			addMember();
			inviteFriendList.clearSelection();
			memberId.setText("");
			break;

		// 초대 목록 멤버 삭제
		case "removeMember":
			int index = memberList.getSelectedIndex();
			if (index >= 0) {
				members.remove(index);
			}
			break;

		// 방 생성
		case "createRoom":
			createRoom();
			break;

		}
	}

	public void reset() {
		members.clear();
		inviteFriendList.clearSelection();
		memberId.setText("");
		groupName.setText("");
	}

	// 업무방 생성 화면에서 입력한 아이디를 초대 목록에 추가
	private void addMember() {
		String id = memberId.getText().trim();

		if (id.isEmpty()) {
			return;
		}
		if (model.getMe() != null && id.equals(model.getMe().getLoginId())) {
			main.showMessage("본인은 자동으로 참여합니다.");
			return;
		}
		if (members.contains(id)) {
			main.showMessage("이미 추가한 친구입니다.");
			return;
		}

		for (int i = 0; i < model.getFriends().size(); i++) {
			if (id.equals(model.getFriends().get(i).getLoginId())) {
				members.addElement(id);
				return;
			}
		}

		main.showMessage("친구 목록에 없는 아이디입니다.");
		return;
	}

	// 업무방 생성 요청
	private void createRoom() {
		if (!memberId.getText().isBlank()) {
			main.showMessage("Enter로 멤버를 먼저 추가해 주세요.");
			return;
		}
		if (groupName.getText().isBlank() || members.isEmpty()) {
			main.showMessage("방 이름과 초대할 멤버를 입력해 주세요.");
			return;
		}
		// 서버에서 허용하는 업무방 이름 길이 검사
		if (groupName.getText().strip().length() > Protocol.MAX_ROOM_NAME) {
			main.showMessage("방 이름은 " + Protocol.MAX_ROOM_NAME + "자까지 입력할 수 있습니다.");
			return;
		}

		ArrayList<String> ids = new ArrayList<>();
		for (int i = 0; i < members.size(); i++) {
			ids.add(members.get(i));
		}
		controller.createRoom(groupName.getText().trim(), ids);
		main.showWorkTab();
	}
}
