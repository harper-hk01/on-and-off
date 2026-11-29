
package server.service;

import java.util.ArrayList;
import java.util.List;

import common.Command;
import dto.common.MessageDTO;
import dto.common.UserDTO;
import dto.request.ChatRequest;
import dto.request.TypingRequest;
import dto.request.BuzzRequest;
import dto.response.TypingNoti;
import dto.response.BuzzRecv;
import server.dao.MessageDAO;
import server.dao.RoomDAO;
import server.dao.UserDAO;
import server.exception.ServiceException;
import server.session.SessionRegistry;

/**
 * 채팅 관련 기능을 담당하는 클래스.
 *
 * - 일반 채팅 메시지 전송 - 입력 중 상태 알림 - 버즈 알림
 */
public class ChatService {

	private final MessageDAO messageDAO;
	private final RoomDAO roomDAO;
	private final UserDAO userDAO;
	private final MeetingService meetingService;
	private final SessionRegistry registry;

	public ChatService(MessageDAO messageDAO, RoomDAO roomDAO, UserDAO userDAO, MeetingService meetingService,
			SessionRegistry registry) {

		this.messageDAO = messageDAO;
		this.roomDAO = roomDAO;
		this.userDAO = userDAO;
		this.meetingService = meetingService;
		this.registry = registry;
	}

	/**
	 * CHAT: 채팅 메시지 전송 (일상 + 업무)
	 *
	 * @param me  메시지를 보내는 사용자 번호 (DB에서 user_id)
	 * @param req 채팅 요청 정보
	 */
	public void sendChat(long me, ChatRequest req) {

		if (req == null) {
			throw new ServiceException("채팅 요청이 없습니다.");
		}

		long roomId = req.getRoomId();
		String content = req.getContent();

		validateContent(content);

		// 요청한 사용자가 해당 방의 멤버인지 확인
		// roomId는 클라이언트가 보낸 값이라 조작될 수 있으므로 서버에서 다시 확인
		if (!roomDAO.isMember(roomId, me)) {
			throw new ServiceException("채팅방에 참여한 사용자만 메시지를 보낼 수 있습니다.");
		}

		UserDTO sender = userDAO.findById(me);

		if (sender == null) {
			throw new ServiceException("사용자를 찾을 수 없습니다.");
		}

		// 메시지를 DB에 저장 + 생성된 메시지 번호 가져오기
		long messageId = messageDAO.insert(roomId, me, content);

		// MeetingService의 회의 중 발언 독려(NUDGE) 판단에 쓰는 마지막 발언 기록
		meetingService.recordSpeech(roomId, me);

		// insert는 id만 돌려주므로, 보낸 시간 등 DB가 만든 값까지 담으려고 다시 조회
		// MessageDAO로 저장된 메시지 정보를 조회해서 조회한 결과를 MessageDTO로 가져온다.
		MessageDTO messageDTO = messageDAO.findById(messageId);

		// 보낼 대상 정리 - 보낸 사람도 포함: 내 화면에도 서버 기준 메시지(id, 시간)를 띄우기 위해
		List<String> memberLoginIds = new ArrayList<>(roomDAO.findMemberLoginIds(roomId));

		// 채팅방의 모든 사용자들에게 메시지 전달
		registry.sendToAll(memberLoginIds, Command.CHAT_RECV, messageDTO);
	}

	/**
	 * TYPING: (일상방) 사용자가 메시지를 입력 중임을 알린다
	 */
	public void typing(long me, TypingRequest req) {

		if (req == null) {
			throw new ServiceException("입력 중 알림 요청이 없습니다.");
		}

		long roomId = req.getRoomId();

		// 요청한 사용자가 해당 채팅방 멤버인지 확인
		if (!roomDAO.isMember(roomId, me)) {
			throw new ServiceException("채팅방 멤버가 아닙니다.");
		}

		UserDTO sender = userDAO.findById(me);

		if (sender == null) {
			throw new ServiceException("사용자 정보를 찾을 수 없습니다.");
		}

		// 본인 화면에는 입력 중 표시가 필요 없으므로 보낸 사람은 제외.
		// 지금은 1:1이라 상대 한 명이면 되지만, 그룹방 확장을 대비해 목록으로 처리
		List<String> memberLoginIds = new ArrayList<>(roomDAO.findMemberLoginIds(roomId));

		memberLoginIds.remove(sender.getLoginId());

		TypingNoti noti = new TypingNoti(roomId, sender.getLoginId());

		registry.sendToAll(memberLoginIds, Command.TYPING_NOTI, noti);
	}

	/**
	 * BUZZ: (일상방) 채팅방 참여자들에게 버즈를 보낸다.
	 */
	public void buzz(long me, BuzzRequest req) {

		if (req == null) {
			throw new ServiceException("버즈 요청이 없습니다.");
		}

		long roomId = req.getRoomId();

		// 요청한 사용자가 채팅방 멤버인지 확인
		if (!roomDAO.isMember(roomId, me)) {
			throw new ServiceException("채팅방에 참여한 사용자만 버즈를 보낼 수 있습니다.");
		}

		UserDTO sender = userDAO.findById(me);

		if (sender == null) {
			throw new ServiceException("사용자를 찾을 수 없습니다.");
		}

		// 버즈는 상대 창을 흔드는 기능이라 보낸 사람은 제외
		List<String> memberLoginIds = new ArrayList<>(roomDAO.findMemberLoginIds(roomId));

		memberLoginIds.remove(sender.getLoginId());

		BuzzRecv noti = new BuzzRecv(roomId, sender.getLoginId());

		registry.sendToAll(memberLoginIds, Command.BUZZ_RECV, noti);
	}

	private void validateContent(String content) {
		if (content == null || content.isBlank()) {
			throw new ServiceException("메시지 내용이 비어있습니다.");
		}
	}
}
