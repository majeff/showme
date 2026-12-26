/* ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
   Module Name          : cc.macloud.core.common.utils.JsonUtils
   Module Description   : 共用 JSON 序列化與解析工具

   Date Created      :
   Original Author   :
   Team              :
   ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++*/
package cc.macloud.core.common.utils;

import java.io.IOException;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public final class JsonUtils {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private JsonUtils() {
	}

	public static String toJSON(Object value) {
		try {
			return MAPPER.writeValueAsString(value);
		} catch (JsonProcessingException e) {
			throw new IllegalArgumentException("Unable to serialize JSON value", e);
		}
	}

	public static JsonNode parse(String json) {
		try {
			return MAPPER.readTree(json);
		} catch (IOException e) {
			throw new IllegalArgumentException("Unable to parse JSON value", e);
		}
	}

	public static Map<String, Object> toMap(String json) {
		return MAPPER.convertValue(parse(json), new TypeReference<Map<String, Object>>() {
		});
	}

	public static String[] readStringArray(String json, String property) {
		JsonNode values = parse(json).get(property);
		if (values == null || !values.isArray()) {
			throw new IllegalArgumentException("JSON property must be an array: " + property);
		}
		String[] result = new String[values.size()];
		for (int i = 0; i < values.size(); i++) {
			result[i] = values.get(i).asText();
		}
		return result;
	}
}
