package client.view.chat;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

// 업무방 회의, 공지 버튼 및 독려 알림
public final class WorkRoomControlPanel extends JPanel {
	private final JLabel nudgeLabel = new JLabel("회의 독려 알림");
	private final JButton startMeeting = new JButton("회의 시작");
	private final JButton endMeeting = new JButton("회의 종료");
	private Timer nudgeTimer;

	public WorkRoomControlPanel(ActionListener actions) {
		super(new BorderLayout());
		add(nudgeLabel, BorderLayout.NORTH);
		nudgeLabel.setHorizontalAlignment(JLabel.CENTER);
		nudgeLabel.setOpaque(true);
		nudgeLabel.setBackground(new java.awt.Color(255, 100, 100));

		JPanel workButtons = new JPanel(new GridLayout(2, 2, 4, 4));
		add(workButtons, BorderLayout.CENTER);
		workButtons.add(startMeeting);
		workButtons.add(endMeeting);

		JButton pinButton = new JButton("공지 설정");
		workButtons.add(pinButton);

		JButton unpinButton = new JButton("공지 해제");
		workButtons.add(unpinButton);
		nudgeLabel.setVisible(false);
		// 회의 상태에 따라 회의 시작/종료 요청
		startMeeting.setActionCommand("meeting");
		startMeeting.addActionListener(actions);
		endMeeting.setActionCommand("meeting");
		endMeeting.addActionListener(actions);

		// 공지 설정
		pinButton.setActionCommand("pin");
		pinButton.addActionListener(actions);
		unpinButton.setActionCommand("unpin");
		unpinButton.addActionListener(actions);
	}

	public void setMeetingState(boolean active) {
		startMeeting.setEnabled(!active);
		endMeeting.setEnabled(active);
		if (!active) {
			nudgeLabel.setVisible(false);
		}
	}

	public void showNudge(String nickname) {
		nudgeLabel.setText("※ " + nickname + " 님, 의견을 내주세요. ※");
		nudgeLabel.setVisible(true);

		if (nudgeTimer == null) {
			nudgeTimer = new Timer(7000, new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					nudgeLabel.setVisible(false);
				}
			});
			nudgeTimer.setRepeats(false);
		}
		nudgeTimer.restart();
	}

	public void stopTimer() {
		if (nudgeTimer != null) {
			nudgeTimer.stop();
		}
	}
}
