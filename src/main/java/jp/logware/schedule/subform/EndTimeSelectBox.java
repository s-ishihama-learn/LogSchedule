package jp.logware.schedule.subform;

import java.util.Map;

import jp.logware.schedule.common.BaseSelectBox;

/**
 * 終了時刻 セレクトボックスクラス
 *
 * @author Shigeru.Ishihama
 * @version 1.0
 */
public class EndTimeSelectBox extends BaseSelectBox {
	public EndTimeSelectBox(Map<String, String> map) {
		super();
		for (String key : map.keySet()) {
			setMapData(key, map.get(key));
		}
	}

	public EndTimeSelectBox() {
		super();
		setMapData("0", "");
		setMapData("1", "SELECT-1");
		setMapData("2", "SELECT-2");
		setMapData("3", "SELECT-3");
	}
}
