package jp.logware.schedule.action.schedule;

import java.sql.Connection;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.struts.Globals;
import org.apache.struts.action.Action;
import org.apache.struts.action.ActionErrors;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.action.ActionMessage;
import org.apache.struts.action.ActionMessages;

import jp.logware.schedule.common.AuthException;
import jp.logware.schedule.common.CommonSession;
import jp.logware.schedule.common.CommonUtility;
import jp.logware.schedule.common.ConnectionPool;
import jp.logware.schedule.common.Param;
import jp.logware.schedule.common.Utility;
import jp.logware.schedule.form.schedule.EditScheduleActionForm;
import jp.logware.schedule.form.schedule.ListScheduleActionForm;
import jp.logware.schedule.form.schedule.ScheduleMonthActionForm;
import jp.logware.schedule.form.schedule.ScheduleWeekActionForm;
import jp.logware.schedule.logic.schedule.EditScheduleLogic;
import jp.logware.schedule.logic.schedule.ScheduleMonthLogic;
import jp.logware.schedule.logic.schedule.ScheduleWeekLogic;

/**
 * スケジュール編集 アクションクラス
 *
 * @author Shigeru.Ishihama
 * @version 1.0
 */
public class EditScheduleAction extends Action {
	public ActionForward execute(ActionMapping mapping, ActionForm form, HttpServletRequest request, HttpServletResponse response) throws Exception {
		ConnectionPool connectionPool = ConnectionPool.getInstance(request);
		Connection dbConn = connectionPool.getConnection();
		dbConn.setAutoCommit(false);
		try {
			HttpSession session = request.getSession(true);
			EditScheduleActionForm frm = (EditScheduleActionForm) form;
			System.out.println("EditScheduleAction:" + frm.getButton());

			ActionMessages messages = new ActionMessages();
			ActionErrors errors = new ActionErrors();
			CommonSession commonSession = (CommonSession) session.getAttribute("CommonSession");

			String forward = "error";
			request.setAttribute("EditScheduleForm", frm);

			if (commonSession == null) {
				throw new AuthException();

			} else if (frm.getButton() == null || frm.getButton().length() == 0) {
				throw new AuthException();

			} else if (frm.getButton().equals("regist")) {
				if (!CommonUtility.checkTimeCompere(frm.getStartTime(), frm.getEndTime())) {
					request.setAttribute("EditScheduleForm", frm);
					ActionMessage error = new ActionMessage("errors.time.compere");
					errors.add("value", error);

				} else {
					if (commonSession.getViewDisp().equals(Param.DISP_MONTH)) {
						ScheduleMonthActionForm f = doRegistMonth(dbConn, commonSession, frm);
						request.setAttribute("ScheduleMonthForm", f);
						forward = "registMonth";

					} else if (commonSession.getViewDisp().equals(Param.DISP_WEEK)) {
						ScheduleWeekActionForm f = doRegistWeek(dbConn, commonSession, frm);
						request.setAttribute("ScheduleWeekForm", f);
						forward = "registWeek";

					} else {
						throw new AuthException();
					}
				}

			} else if (frm.getButton().equals("edit")) {
				if (!CommonUtility.checkTimeCompere(frm.getStartTime(), frm.getEndTime())) {
					request.setAttribute("EditScheduleForm", frm);
					ActionMessage error = new ActionMessage("errors.time.compere");
					errors.add("value", error);

				} else {
					if (commonSession.getViaList().equals(Param.MODE_ON)) {
						ListScheduleActionForm f = doEditList(dbConn, commonSession, frm);
						request.setAttribute("ListScheduleForm", f);
						forward = "editList";

					} else {
						if (commonSession.getViewDisp().equals(Param.DISP_MONTH)) {
							ScheduleMonthActionForm f = doEditMonth(dbConn, commonSession, frm);
							request.setAttribute("ScheduleMonthForm", f);
							forward = "editMonth";

						} else if (commonSession.getViewDisp().equals(Param.DISP_WEEK)) {
							ScheduleWeekActionForm f = doEditWeek(dbConn, commonSession, frm);
							request.setAttribute("ScheduleWeekForm", f);
							forward = "editWeek";

						} else {
							throw new AuthException();
						}
					}
				}

			} else if (frm.getButton().equals("delete")) {
				if (commonSession.getViaList().equals(Param.MODE_ON)) {
					ListScheduleActionForm f = doDeleteList(dbConn, commonSession, frm);
					request.setAttribute("ListScheduleForm", f);
					forward = "deleteList";

				} else {
					if (commonSession.getViewDisp().equals(Param.DISP_MONTH)) {
						ScheduleMonthActionForm f = doDeleteMonth(dbConn, commonSession, frm);
						request.setAttribute("ScheduleMonthForm", f);
						forward = "deleteMonth";

					} else if (commonSession.getViewDisp().equals(Param.DISP_WEEK)) {
						ScheduleWeekActionForm f = doDeleteWeek(dbConn, commonSession, frm);
						request.setAttribute("ScheduleWeekForm", f);
						forward = "deleteWeek";

					} else {
						throw new AuthException();
					}
				}

			} else if (frm.getButton().equals("cancel")) {
				if (commonSession.getViaList().equals(Param.MODE_ON)) {
					ListScheduleActionForm f = doCancelList(dbConn, commonSession, frm);
					request.setAttribute("ListScheduleForm", f);
					forward = "cancelList";

				} else {
					if (commonSession.getViewDisp().equals(Param.DISP_MONTH)) {
						ScheduleMonthActionForm f = doCancelMonth(dbConn, commonSession);
						request.setAttribute("ScheduleMonthForm", f);
						forward = "cancelMonth";

					} else if (commonSession.getViewDisp().equals(Param.DISP_WEEK)) {
						ScheduleWeekActionForm f = doCancelWeek(dbConn, commonSession);
						request.setAttribute("ScheduleWeekForm", f);
						forward = "cancelWeek";

					} else {
						throw new AuthException();
					}
				}

			} else {
				throw new AuthException();
			}

			dbConn.commit();

			saveMessages(request, messages);
			request.setAttribute(Globals.ERROR_KEY, errors);

			return mapping.findForward(forward);

		} catch (Exception e) {
			dbConn.rollback();
			e.printStackTrace();
			throw e;

		} finally {
			dbConn.setAutoCommit(true);
			connectionPool.releaseConnection(dbConn);
		}
	}

	/**
	 * 新規登録（月表示）
	 * @param dbConn
	 * @param commonSession
	 * @param frm
	 * @return
	 * @throws Exception
	 */
	private ScheduleMonthActionForm doRegistMonth(Connection dbConn, CommonSession commonSession, EditScheduleActionForm frm) throws Exception {
		EditScheduleLogic logic = new EditScheduleLogic(dbConn);
		logic.registData(frm);

		String userId = commonSession.getViewUserId();
		String viewDate = Utility.getDate(commonSession.getViewDate());
		ScheduleMonthLogic flogic = new ScheduleMonthLogic(dbConn);
		ScheduleMonthActionForm f = flogic.getForm(userId, viewDate, commonSession);
		return f;
	}

	/**
	 * 新規登録（週表示）
	 * @param dbConn
	 * @param commonSession
	 * @param frm
	 * @return
	 * @throws Exception
	 */
	private ScheduleWeekActionForm doRegistWeek(Connection dbConn, CommonSession commonSession, EditScheduleActionForm frm) throws Exception {
		EditScheduleLogic logic = new EditScheduleLogic(dbConn);
		logic.registData(frm);

		String userId = commonSession.getUserId();
		String viewDate = Utility.getDate(commonSession.getViewDate());
		ScheduleWeekLogic flogic = new ScheduleWeekLogic(dbConn);
		ScheduleWeekActionForm f = flogic.getForm(userId, viewDate, commonSession);
		return f;
	}

	/**
	 * 更新処理（月表示）
	 * @param dbConn
	 * @param commonSession
	 * @param frm
	 * @return
	 * @throws Exception
	 */
	private ScheduleMonthActionForm doEditMonth(Connection dbConn, CommonSession commonSession, EditScheduleActionForm frm) throws Exception {
		EditScheduleLogic logic = new EditScheduleLogic(dbConn);
		logic.updateData(frm);

		String userId = commonSession.getViewUserId();
		String viewDate = Utility.getDate(commonSession.getViewDate());
		ScheduleMonthLogic flogic = new ScheduleMonthLogic(dbConn);
		ScheduleMonthActionForm f = flogic.getForm(userId, viewDate, commonSession);
		return f;
	}

	/**
	 * 更新処理（週表示）
	 * @param dbConn
	 * @param commonSession
	 * @param frm
	 * @return
	 * @throws Exception
	 */
	private ScheduleWeekActionForm doEditWeek(Connection dbConn, CommonSession commonSession, EditScheduleActionForm frm) throws Exception {
		EditScheduleLogic logic = new EditScheduleLogic(dbConn);
		logic.updateData(frm);

		String userId = commonSession.getUserId();
		String viewDate = Utility.getDate(commonSession.getViewDate());
		ScheduleWeekLogic flogic = new ScheduleWeekLogic(dbConn);
		ScheduleWeekActionForm f = flogic.getForm(userId, viewDate, commonSession);
		return f;
	}

	/**
	 * 更新処理（一覧表示）
	 * @param dbConn
	 * @param commonSession
	 * @param frm
	 * @return
	 * @throws Exception
	 */
	private ListScheduleActionForm doEditList(Connection dbConn, CommonSession commonSession, EditScheduleActionForm frm) throws Exception {
		EditScheduleLogic logic = new EditScheduleLogic(dbConn);
		logic.updateData(frm);

		ListScheduleActionForm f = logic.getListForm(commonSession.getViewUserId(), frm.getViewDate());
		return f;
	}

	/**
	 * 削除処理（月表示）
	 * @param dbConn
	 * @param commonSession
	 * @param frm
	 * @return
	 * @throws Exception
	 */
	private ScheduleMonthActionForm doDeleteMonth(Connection dbConn, CommonSession commonSession, EditScheduleActionForm frm) throws Exception {
		EditScheduleLogic logic = new EditScheduleLogic(dbConn);
		logic.removeData(frm);

		String userId = commonSession.getViewUserId();
		String viewDate = Utility.getDate(commonSession.getViewDate());
		ScheduleMonthLogic flogic = new ScheduleMonthLogic(dbConn);
		ScheduleMonthActionForm f = flogic.getForm(userId, viewDate, commonSession);
		return f;
	}

	/**
	 * 削除処理（週表示）
	 * @param dbConn
	 * @param commonSession
	 * @param frm
	 * @return
	 * @throws Exception
	 */
	private ScheduleWeekActionForm doDeleteWeek(Connection dbConn, CommonSession commonSession, EditScheduleActionForm frm) throws Exception {
		EditScheduleLogic logic = new EditScheduleLogic(dbConn);
		logic.removeData(frm);

		String userId = commonSession.getUserId();
		String viewDate = Utility.getDate(commonSession.getViewDate());
		ScheduleWeekLogic flogic = new ScheduleWeekLogic(dbConn);
		ScheduleWeekActionForm f = flogic.getForm(userId, viewDate, commonSession);
		return f;
	}

	/**
	 * 削除処理（一覧表示）
	 * @param dbConn
	 * @param commonSession
	 * @param frm
	 * @return
	 * @throws Exception
	 */
	private ListScheduleActionForm doDeleteList(Connection dbConn, CommonSession commonSession, EditScheduleActionForm frm) throws Exception {
		EditScheduleLogic logic = new EditScheduleLogic(dbConn);
		logic.removeData(frm);

		ListScheduleActionForm f = logic.getListForm(commonSession.getViewUserId(), frm.getViewDate());
		return f;
	}

	/**
	 * キャンセル（月表示）
	 * @param dbConn
	 * @param commonSession
	 * @return
	 * @throws Exception
	 */
	private ScheduleMonthActionForm doCancelMonth(Connection dbConn, CommonSession commonSession) throws Exception {
		String userId = commonSession.getViewUserId();
		String viewDate = Utility.getDate(commonSession.getViewDate());
		ScheduleMonthLogic logic = new ScheduleMonthLogic(dbConn);
		ScheduleMonthActionForm f = logic.getForm(userId, viewDate, commonSession);
		return f;
	}

	/**
	 * キャンセル（週表示）
	 * @param dbConn
	 * @param commonSession
	 * @return
	 * @throws Exception
	 */
	private ScheduleWeekActionForm doCancelWeek(Connection dbConn, CommonSession commonSession) throws Exception {
		String userId = commonSession.getUserId();
		String viewDate = Utility.getDate(commonSession.getViewDate());
		ScheduleWeekLogic logic = new ScheduleWeekLogic(dbConn);
		ScheduleWeekActionForm f = logic.getForm(userId, viewDate, commonSession);
		return f;
	}

	/**
	 * キャンセル（一覧表示）
	 * @param dbConn
	 * @param commonSession
	 * @param frm
	 * @return
	 * @throws Exception
	 */
	private ListScheduleActionForm doCancelList(Connection dbConn, CommonSession commonSession, EditScheduleActionForm frm) throws Exception {
		EditScheduleLogic logic = new EditScheduleLogic(dbConn);
		ListScheduleActionForm f = logic.getListForm(commonSession.getViewUserId(), frm.getViewDate());
		return f;
	}
}
