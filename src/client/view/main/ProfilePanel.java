package client.view.main;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import client.controller.ChatController;
import client.view.MainView;
import common.Protocol;
import dto.common.Status;
import dto.common.UserDTO;

// 5. 프로필 수정 화면
public final class ProfilePanel extends JPanel implements ActionListener {
	private final MainView main;
	private final ChatController controller;
	// 프로필 수정 화면 입력값들
	private final JTextField profileName = new JTextField();
	private final JTextArea profileText = new JTextArea(3, 15);
	// 라디오버튼, 버튼 그룹화로 상태 1개만 선택 가능하도록
	private final JRadioButton online = new JRadioButton("온라인");
	private final JRadioButton away = new JRadioButton("자리 비움");
	private final ButtonGroup statusGroup = new ButtonGroup();

	public ProfilePanel(MainView main, ChatController controller) {
		super(new BorderLayout());
		this.main = main;
		this.controller = controller;
		JPanel profileForm = new JPanel(new GridLayout(0, 1, 4, 6));
		add(profileForm, BorderLayout.NORTH);
		profileForm.add(new JLabel("닉네임"));
		profileForm.add(profileName);
		profileForm.add(new JLabel("상태 메시지"));

		JScrollPane profileScroll = new JScrollPane();
		profileForm.add(profileScroll);
		profileScroll.setViewportView(profileText);

		JPanel statusRow = new JPanel();
		profileForm.add(statusRow);
		statusRow.add(online);
		statusRow.add(away);
		statusGroup.add(online);
		statusGroup.add(away);

		JButton saveButton = new JButton("수정하기");
		profileForm.add(saveButton);
		saveButton.setActionCommand("saveProfile");
		saveButton.addActionListener(this);

		JButton profileBack = new JButton("돌아가기");
		profileForm.add(profileBack);
		profileBack.setActionCommand("showMain");
		profileBack.addActionListener(this);
	}

	@Override
	public void actionPerformed(ActionEvent event) {
		switch (event.getActionCommand()) {
		// 메인화면 페이지 표시
		case "showMain":
			main.showMain();
			break;

		// 수정한 프로필로 변경 요청
		case "saveProfile":
			saveProfile();
			break;

		}
	}

	public void loadProfile(UserDTO me) {
		profileName.setText(me.getNickname());
		profileText.setText(me.getStatusMessage());
		statusGroup.clearSelection();
		online.setSelected(me.getStatus() == Status.ONLINE);
		away.setSelected(me.getStatus() == Status.AWAY);
	}

	// 수정한 프로필 정보 / 접속 상태를 컨트롤러에 전달하는 메소드
	private void saveProfile() {
		String nickname = profileName.getText().trim();
		String statusMessage = profileText.getText().trim();

		if (nickname.isBlank()) {
			main.showMessage("닉네임을 입력해 주세요.");
			return;
		}

		// 서버에서 거절되면 내 화면에만 바뀐 값이 남으므로 보내기 전에 길이를 먼저 확인
		if (nickname.length() > Protocol.MAX_NICKNAME) {
			main.showMessage("닉네임은 " + Protocol.MAX_NICKNAME + "자까지 쓸 수 있습니다.");
			return;
		}

		if (statusMessage.length() > Protocol.MAX_STATUS_MESSAGE) {
			main.showMessage("상태 메시지는 " + Protocol.MAX_STATUS_MESSAGE + "자까지 쓸 수 있습니다.");
			return;
		}

		controller.updateProfile(nickname, statusMessage);
		if (online.isSelected()) {
			controller.changeStatus(Status.ONLINE);
		} else if (away.isSelected()) {
			controller.changeStatus(Status.AWAY);
		}
		main.showMain();
	}
}
