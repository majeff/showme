package cc.macloud.core.common.entity;

import java.util.EnumSet;
import java.util.UUID;

import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.generator.BeforeExecutionGenerator;
import org.hibernate.generator.EventType;

/** 產生與既有 32 字元主鍵欄位相容的 UUID。 */
public class CompactUuidGenerator implements BeforeExecutionGenerator {
	private static final long serialVersionUID = 1L;

	@Override
	public String generate(SharedSessionContractImplementor session, Object owner, Object currentValue,
			EventType eventType) {
		return UUID.randomUUID().toString().replace("-", "");
	}

	@Override
	public EnumSet<EventType> getEventTypes() {
		return EnumSet.of(EventType.INSERT);
	}
}
