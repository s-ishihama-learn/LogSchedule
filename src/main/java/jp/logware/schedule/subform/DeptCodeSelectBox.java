package jp.logware.schedule.subform;

import java.util.Map;

import jp.logware.schedule.common.BaseSelectBox;

/**
 * 所属名 セレクトボックスクラス
 *
 * @author Shigeru.Ishihama
 * @version 1.0
 */
public class DeptCodeSelectBox extends BaseSelectBox {
	public DeptCodeSelectBox(Map<String, String> map) {
		super();
		for (String key : map.keySet()) {
			setMapData(key, map.get(key));
		}
	}

	public DeptCodeSelectBox() {
		super();
		setMapData("0", "");
		setMapData("1", "SELECT-1");
		setMapData("2", "SELECT-2");
		setMapData("3", "SELECT-3");
	}
}
