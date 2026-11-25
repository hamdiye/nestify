package com.nestify.policies;

import org.springframework.stereotype.Component;

import com.nestify.core.exception.ForbiddenOperationException;
import com.nestify.entities.Event;
import com.nestify.entities.House;
import com.nestify.helpers.HouseServiceHelper;

import lombok.AllArgsConstructor;

@Component
@AllArgsConstructor
public class EventPolicy {
	private HouseServiceHelper houseHelper;

	public void validateEventOperation(House house, Long userId) {
		if (houseHelper.isNotMember(house, userId)) {
			throw new ForbiddenOperationException("Kullanıcı bu evin üyesi değil!");
		}
	}

	public void validateEventBelogsToHouse(Event event, Long houseId) {
		if (!event.getHouse().getId().equals(houseId)) {
			throw new ForbiddenOperationException("Bu etkinlik belirtilen eve ait değil!");
		}
	}
}
