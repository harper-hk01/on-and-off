package client.view.common;

import java.awt.Component;
import java.util.List;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;

import client.model.ChatModel;
import dto.common.ChatRoomDTO;
import dto.common.MessageDTO;
import dto.common.RoomType;
import dto.common.UserDTO;

// 친구와 채팅방 목록의 한 행을 표시하는 렌더러
public final class ListRenderer extends DefaultListCellRenderer {
	private final ChatModel model;

	public ListRenderer(ChatModel model) {
		this.model = model;
	}

	@Override
	public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected,
			boolean focus) {
		super.getListCellRendererComponent(list, "", index, selected, focus);

		if (value instanceof UserDTO user) {
			String status = "[" + user.getStatus() + "]";
			String message = user.getStatusMessage();

			// 친구 목록: 상태 / 이름 / 상태메시지
			setText(String.format("%-12s %-16s %s", status, user.getNickname(), message == null ? "" : message));

		} else if (value instanceof ChatRoomDTO room) {
			UserDTO other = RoomDisplayHelper.peer(room, model);
			String name = RoomDisplayHelper.roomTitle(room, other);

			List<MessageDTO> history = model.getMessages(room.getRoomId());
			String preview = history.isEmpty() ? "" : history.get(history.size() - 1).getContent();
			if (room.isHasNew()) {
				preview = "【NEW】 " + preview;
			}

			if (room.getRoomType() == RoomType.DAILY) {
				// 일상방 목록: 상태 / 상대 이름 / 메시지 미리보기
				String status = other == null ? "" : "[" + other.getStatus() + "]";
				setText(String.format("%-12s %-16s %s", status, name, preview));
			} else {
				// 업무방 목록: 방 이름 / 멤버 수 / 메시지 미리보기
				String count = room.getMembers() == null ? "" : "멤버 " + room.getMembers().size() + "명";
				setText(String.format("%-20s %-10s %s", name, count, preview));
			}
		}
		return this;
	}
}
