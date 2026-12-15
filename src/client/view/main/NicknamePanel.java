package client.view.main;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import client.view.MainView;
import common.Protocol;

// 3. 닉네임 설정 화면
public final class NicknamePanel extends JPanel {
	// 닉네임 설정화면 입력값
	private final JTextField nickname = new JTextField();

	public NicknamePanel(MainView main) {
		super(new BorderLayout());
		JPanel nicknameForm = new JPanel(new GridLayout(0, 1, 4, 6));
		add(nicknameForm, BorderLayout.NORTH);
		nicknameForm.add(new JLabel("사용하실 닉네임을 입력해 주세요."));
		nicknameForm.add(nickname);

		JButton joinButton = new JButton("가입 완료");
		nicknameForm.add(joinButton);

		ActionListener submit = event -> {
			String name = nickname.getText().trim();

			if (name.isBlank()) {
				main.showMessage("닉네임을 입력해 주세요.");
				return;
			}

			// 닉네임 길이 검사
			if (name.length() > Protocol.MAX_NICKNAME) {
				main.showMessage("닉네임은 " + Protocol.MAX_NICKNAME + "자까지 쓸 수 있습니다.");
				return;
			}

			main.submitJoin(name);
		};
		joinButton.addActionListener(submit);
		nickname.addActionListener(submit);
		JButton backToJoin = new JButton("이전");
		nicknameForm.add(backToJoin);
		backToJoin.addActionListener(event -> main.backToJoin());
	}

	public void focusInput() {
		nickname.requestFocusInWindow();
	}

	public void reset() {
		nickname.setText("");
	}
}
