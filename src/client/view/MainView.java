package client.view;

import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import client.controller.ChatController;
import client.model.ChatModel;
import client.view.common.RoomDisplayHelper;
import client.view.main.GroupPanel;
import client.view.main.JoinPanel;
import client.view.main.LoginPanel;
import client.view.main.MainTabPanel;
import client.view.main.NicknamePanel;
import client.view.main.ProfilePanel;
import dto.common.ChatRoomDTO;
import dto.common.MessageDTO;
import dto.common.RoomType;

/** 각 화면의 전환과 컨트롤러에서 오는 알림을 담당한다. */
public class MainView extends JFrame {
	private final ChatModel model;
	private final CardLayout cards = new CardLayout();
	private final JPanel pages = new JPanel(cards);

	private final LoginPanel login;
	private final JoinPanel join;
	private final NicknamePanel nickname;
	private final MainTabPanel mainTabs;
	private final ProfilePanel profile;
	private final GroupPanel group;

	public MainView(ChatController controller, ChatModel model) {
		this.model = model;
		setTitle("온앤오프");
		setSize(390, 570);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setContentPane(pages);

		// 1. 로그인 화면
		login = new LoginPanel(this, controller);

		// 2. 회원가입 화면
		join = new JoinPanel(this, controller);

		// 3. 닉네임 설정 화면
		nickname = new NicknamePanel(this);

		// 4. 메인 화면
		mainTabs = new MainTabPanel(this, controller, model);

		// 5. 프로필 수정 화면
		profile = new ProfilePanel(this, controller);

		// 6. 업무방 생성 화면
		group = new GroupPanel(this, controller, model);

		pages.add(login, "login");
		pages.add(join, "join");
		pages.add(nickname, "nickname");
		pages.add(mainTabs, "main");
		pages.add(profile, "profile");
		pages.add(group, "group");
	}

	public void showLogin() {
		login.reset();
		join.reset();
		nickname.reset();
		mainTabs.reset();
		cards.show(pages, "login");
		setVisible(true);
	}

	public void showJoin() {
		join.resetIdCheck();
		backToJoin();
	}

	public void backToJoin() {
		cards.show(pages, "join");
	}

	public void showNickname() {
		cards.show(pages, "nickname");
		nickname.focusInput();
	}

	public void submitJoin(String name) {
		join.submit(name);
	}

	public void finishIdCheck(boolean success, String message) {
		join.finishIdCheck(success, message);
	}

	public void editProfile() {
		if (model.getMe() != null) {
			profile.loadProfile(model.getMe());
			cards.show(pages, "profile");
		}
	}

	public void showGroup() {
		group.reset();
		cards.show(pages, "group");
	}

	public void showWorkTab() {
		showMain();
		mainTabs.selectWorkTab();
	}

	public void showMain() {
		refreshMyInfo();
		cards.show(pages, "main");
	}

	public void refreshMyInfo() {
		mainTabs.refreshMyInfo();
	}

	public void showMessage(String text) {
		String title = "시스템 알림";
		JOptionPane.showMessageDialog(this, text, title, JOptionPane.INFORMATION_MESSAGE);
	}

	public void showPopup(MessageDTO msg) {
		ChatRoomDTO room = model.getRoom(msg.getRoomId());
		String title = "새 채팅";

		if (room != null) {
			title = room.getRoomType() == RoomType.DAILY ? "일상 채팅 알림"
					: "업무 채팅 알림 · " + RoomDisplayHelper.roomTitle(room, null);
		}

		JOptionPane.showMessageDialog(this, msg.getSenderNickname() + " : " + msg.getContent(), title,
				JOptionPane.PLAIN_MESSAGE);
	}

	@Override
	public void dispose() {
		mainTabs.detach();
		super.dispose();
	}
}
