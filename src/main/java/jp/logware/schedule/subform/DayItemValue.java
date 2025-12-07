package jp.logware.schedule.subform;

/**
 * 月表示 アクションフォーム用サブクラス<br>
 * DayItemValueクラス
 *
 * @author Shigeru.Ishihama
 * @version 1.0
 */
public class DayItemValue {
	/**
	 * ユーザid
	 */
	private String userId;

	/**
	 * 利用者名
	 */
	private String userName;

	/**
	 * 作業日
	 */
	private String viewDate;

	/**
	 * 連番
	 */
	private String seq;

	/**
	 * 予定開始時刻
	 */
	private String startTime;

	/**
	 * 予定終了時刻
	 */
	private String endTime;

	/**
	 * タイトル
	 */
	private String title;

	/**
	 * 内容
	 */
	private String body;

	/**
	 * 複数フラグ
	 */
	private String multi;

	/**
	 * コンストラクタ
	 */
	public DayItemValue() {
		startTime = "";
		endTime = "";
		title = "";
		userId = "";
		viewDate = "";
		seq = "";
		body = "";
		multi = "";
	}

	/**
	 * 予定開始時刻のゲッター
	 *
	 * @return 予定開始時刻
	 */
	public String getStartTime() {
		return startTime;
	}

	/**
	 * 予定開始時刻のセッター
	 *
	 * @param startTime 予定開始時刻
	 */
	public void setStartTime(String startTime) {
		this.startTime = startTime;
	}

	/**
	 * 予定終了時刻を取得します。
	 * @return 予定終了時刻
	 */
	public String getEndTime() {
	    return endTime;
	}

	/**
	 * 予定終了時刻を設定します。
	 * @param endTime 予定終了時刻
	 */
	public void setEndTime(String endTime) {
	    this.endTime = endTime;
	}

	/**
	 * タイトルのゲッター
	 *
	 * @return タイトル
	 */
	public String getTitle() {
		return title;
	}

	/**
	 * タイトルのセッター
	 *
	 * @param title タイトル
	 */
	public void setTitle(String title) {
		this.title = title;
	}

	/**
	 * ユーザidのゲッター
	 *
	 * @return ユーザid
	 */
	public String getUserId() {
		return userId;
	}

	/**
	 * ユーザidのセッター
	 *
	 * @param userId ユーザid
	 */
	public void setUserId(String userId) {
		this.userId = userId;
	}

	/**
	 * 利用者名を取得します。
	 * @return 利用者名
	 */
	public String getUserName() {
	    return userName;
	}

	/**
	 * 利用者名を設定します。
	 * @param userName 利用者名
	 */
	public void setUserName(String userName) {
	    this.userName = userName;
	}

	/**
	 * 作業日のゲッター
	 *
	 * @return 作業日
	 */
	public String getViewDate() {
		return viewDate;
	}

	/**
	 * 作業日のセッター
	 *
	 * @param viewDate 作業日
	 */
	public void setViewDate(String viewDate) {
		this.viewDate = viewDate;
	}

	/**
	 * 連番のゲッター
	 *
	 * @return 連番
	 */
	public String getSeq() {
		return seq;
	}

	/**
	 * 連番のセッター
	 *
	 * @param seq 連番
	 */
	public void setSeq(String seq) {
		this.seq = seq;
	}

	/**
	 * 内容を取得します。
	 * @return 内容
	 */
	public String getBody() {
	    return body;
	}

	/**
	 * 内容を設定します。
	 * @param body 内容
	 */
	public void setBody(String body) {
	    this.body = body;
	}

	/**
	 * 複数フラグを取得します。
	 * @return 複数フラグ
	 */
	public String getMulti() {
	    return multi;
	}

	/**
	 * 複数フラグを設定します。
	 * @param multi 複数フラグ
	 */
	public void setMulti(String multi) {
	    this.multi = multi;
	}
}
