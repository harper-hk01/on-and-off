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

import client.controller.ChatController;
import client.view.MainView;

// 1. 로그인 화면
public final class LoginPanel extends JPanel implements ActionListener {
	private final MainView main;
	private final ChatController controller;
	// 로그인 화면 입력값(기존 계정 아이디/비번)
	private final JTextField loginId = new JTextField();
	private final JPasswordField loginPassword = new JPasswordField();

	public LoginPanel(MainView main, ChatController controller) {
		super(new BorderLayout());
		this.main = main;
		this.controller = controller;
		JPanel loginForm = new JPanel(new GridLayout(0, 1, 4, 6));
		add(loginForm, BorderLayout.NORTH);
		loginForm.add(new JLabel("온앤오프"));
		loginForm.add(new JLabel("아이디"));
		loginForm.add(loginId);
		loginForm.add(new JLabel("비밀번호"));
		loginForm.add(loginPassword);

		JButton loginButton = new JButton("로그인");
		loginForm.add(loginButton);
		loginButton.setActionCommand("login");
		loginButton.addActionListener(this);

		loginPassword.setActionCommand("login");
		loginPassword.addActionListener(this);

		JButton joinLink = new JButton("회원가입");
		loginForm.add(joinLink);
		joinLink.setActionCommand("showJoin");
		joinLink.addActionListener(this);
	}

	@Override
	public void actionPerformed(ActionEvent event) {
		switch (event.getActionCommand()) {
		// 회원가입 페이지 표시
		case "showJoin":
			main.showJoin();
			break;
		// 로그인 상황
		case "login":
			// 로그인 입력값이 비어있는지 검사
			if (loginId.getText().isBlank() || loginPassword.getPassword().length == 0) {
				main.showMessage("아이디와 비밀번호를 입력해 주세요.");
				return;
			}
			// 컨트롤러에 로그인 요청
			controller.login(loginId.getText().trim(), new String(loginPassword.getPassword()));
			reset();
			break;
		}
	}

	public void reset() {
		loginId.setText("");
		loginPassword.setText("");
	}
}
