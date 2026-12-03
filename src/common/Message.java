package common;

import java.lang.reflect.Type;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

/**
 * 네트워크로 오가는 메시지 한 줄 {"type":"명령어","data":{...}}을 자바 객체로 표현한다. JSON 변환(Gson)은 이
 * 클래스에서만 한다.
 */

public class Message {
	// DTO 안의 null 필드도 빼지 않고 "이름": null 로 보내도록 설정한 Gson
	private static final Gson GSON = new GsonBuilder().serializeNulls().create(); 

	private final Command type; // 무슨 요청·응답인지 (LOGIN, CHAT_RECV ...)
	private final Object data; // 함께 보내는 내용(요청·결과·알림 DTO). 없으면 null.

	public Message(Command type, Object data) {
		this.type = type;
		this.data = data;
	}

	public Message(Command type) { // data가 없는 메시지용 (예: LOGOUT)
		this(type, null);
	}

	// ===== 보낼 때: Message → JSON 한 줄 =====
	public String toLine() {
		JsonObject obj = new JsonObject();
		obj.addProperty("type", type.name());
		// data가 null이면 받는 쪽이 항상 같은 모양을 받도록 빈 객체 {}로 보냄
		obj.add("data", data == null ? new JsonObject() : GSON.toJsonTree(data));
		return GSON.toJson(obj);
	}

	// ===== 받을 때: JSON 한 줄 → Message =====
	public static Message parse(String line) {
		try {
			JsonObject obj = JsonParser.parseString(line).getAsJsonObject();

			if (!obj.has("type")) {
				throw new IllegalArgumentException("type이 없습니다.");
			}
			// 꺼낸 type 값을 enum으로 바꿔 담음. 없는 명령어 이름이면 valueOf가 예외를 던짐
			Command type = Command.valueOf(obj.get("type").getAsString()); 

			Object data = null; // 어떤 명령어의 DTO든 다 받을 수 있는 Object 타입으로 선언

			Type dataType = type.getDataType();
			JsonElement dataEl = obj.get("data");

			if (dataType != null && dataEl != null && !dataEl.isJsonNull()) {
				data = GSON.fromJson(dataEl, dataType);
			}

			return new Message(type, data);
		} catch (JsonParseException e) { // JSON 문법이 아니거나 data가 DTO 모양과 다름
			throw new IllegalArgumentException("JSON 형식이 아닙니다.", e);
		} catch (IllegalStateException e) { // JSON이지만 { } 객체가 아님 (예: 배열, 숫자)
			throw new IllegalArgumentException("메시지 형식이 아닙니다.", e);
		}
	}

	// ===== Message 밖에서 Message를 쓰기 위한 창구 =====
	public Command getType() { // 무슨 명령어인지 (Dispatcher·Controller의 switch에서 씀)
		return type;
	}

	public Object getData() { // DTO (꺼낼 때 (LoginRequest) 처럼 형변환해서 씀)
		return data;
	}

	@Override
	public String toString() { // 로그 출력용. 비밀번호가 찍히지 않도록 type만
		return "Message[" + type + "]";
	}
}
