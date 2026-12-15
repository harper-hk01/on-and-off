package client.view.main;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import client.controller.ChatController;
import client.view.MainView;
import common.Protocol;

// 2. 회원가입 화면
public final class JoinPanel extends JPanel implements ActionListener {
	private final MainView main;
	private final ChatController controller;
	// 회원가입 화면 입력값(새 계정 아이디/비번)
	private final JTextField joinId = new JTextField();
	private final JPasswordField joinPassword = new JPasswordField();

	// 중복검사
	private final JButton checkButton = new JButton("중복확인");
	private final JButton nextButton = new JButton("닉네임 설정으로");

	private String checkingId; // 서버에 확인을 요청한 아이디
	private String checkedId; // 서버에서 사용 가능하다고 확인한 아이디

	public JoinPanel(MainView main, ChatController controller) {
		super(new BorderLayout());
		this.main = main;
		this.controller = controller;
		JPanel joinForm = new JPanel(new GridLayout(0, 1, 4, 6));
		add(joinForm, BorderLayout.NORTH);
		joinForm.add(new JLabel("회원가입"));
		joinForm.add(new JLabel("아이디"));

		JPanel checkRow = new JPanel(new BorderLayout());
		joinForm.add(checkRow);
		checkRow.add(joinId, BorderLayout.CENTER);

		checkRow.add(checkButton, BorderLayout.EAST);
		checkButton.setActionCommand("checkId");
		checkButton.addActionListener(this);
		joinForm.add(new JLabel("비밀번호"));
		joinForm.add(joinPassword);

		joinForm.add(nextButton);
		nextButton.setActionCommand("showNickname");
		nextButton.addActionListener(this);
		joinIdDocumentListener();

		JButton backToLogin = new JButton("로그인으로");
		joinForm.add(backToLogin);
		backToLogin.setActionCommand("showLogin");
		backToLogin.addActionListener(this);
	}

	@Override
	public void actionPerformed(ActionEvent event) {
		switch (event.getActionCommand()) {
		// 로그인 페이지 표시
		case "showLogin":
			main.showLogin();
			break;

		case "checkId": {
			if (!checkButton.isEnabled()) {
				return;
			}

			String id = joinId.getText();
			if (!isValidJoinId(id)) {
				return;
			}

			resetIdCheck(); // 같은 아이디를 다시 확인할 때도 이전 통과 상태 해제
			checkingId = id;
			checkButton.setEnabled(false);
			controller.checkId(id);
			break;
		}

		case "showNickname": {
			if (!isValidJoinId(joinId.getText())) {
				return;
			}

			if (!isIdChecked()) {
				main.showMessage("아이디 중복확인을 해야 다음 단계로 이동할 수 있습니다.");
				return;
			}

			String password = new String(joinPassword.getPassword());
			if (password.isBlank()) {
				main.showMessage("비밀번호를 입력해 주세요.");
				return;
			}

			if (password.length() > Protocol.MAX_PASSWORD || !password.matches(Protocol.PASSWORD_PATTERN)) {
				main.showMessage("비밀번호는 숫자만 사용해 " + Protocol.MAX_PASSWORD + "자 이하로 입력해 주세요.");
				return;
			}

			main.showNickname();
			break;
		}
		}
	}

	// 아이디 중복 검사
	private void joinIdDocumentListener() {
		joinId.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				resetIdCheck();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				resetIdCheck();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				// 일반 JTextField에서는 문서 스타일 변경을 처리할 필요가 없음
			}
		});
	}

	// 중복 검사 보조 메소드

	public void resetIdCheck() {
		checkingId = null;
		checkedId = null;
	}

	private boolean isIdChecked() {
		return joinId.getText().equals(checkedId);
	}

	private boolean isValidJoinId(String id) {
		if (id.isBlank()) {
			main.showMessage("아이디를 입력해 주세요.");
			return false;
		}

		if (id.length() > Protocol.MAX_LOGIN_ID || !id.matches(Protocol.LOGIN_ID_PATTERN)) {
			main.showMessage("아이디는 영문 소문자와 숫자만 사용해 " + Protocol.MAX_LOGIN_ID + "자 이하로 입력해 주세요.");
			return false;
		}

		return true;
	}

	public void finishIdCheck(boolean success, String message) {
		checkButton.setEnabled(true);

		if (checkingId == null) {
			return; // 요청 후 아이디를 수정했거나 로그인 화면으로 돌아간 경우
		}

		if (success) {
			checkedId = checkingId;
		}
		checkingId = null;

		main.showMessage(message);
	}

	public void reset() {
		joinId.setText("");
		joinPassword.setText("");
		resetIdCheck();
	}

	public void submit(String nickname) {
		if (!isIdChecked()) {
			main.showMessage("아이디 중복확인을 해 주세요.");
			main.showJoin();
			return;
		}
		controller.join(checkedId, new String(joinPassword.getPassword()), nickname);
	}
}
