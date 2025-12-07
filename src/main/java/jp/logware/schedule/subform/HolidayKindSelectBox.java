package jp.logware.schedule.subform;

import java.util.Map;

import jp.logware.schedule.common.BaseSelectBox;

public class HolidayKindSelectBox extends BaseSelectBox {
	public HolidayKindSelectBox(Map<String, String> map) {
		super();
		for (String key : map.keySet()) {
			setMapData(key, map.get(key));
		}
	}
}
