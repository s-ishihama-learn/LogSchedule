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
import org.apache.struts.action.ActionMessages;

import beachstone.date.DateUtility;
import beachstone.date.SqlDateUtility;
import jp.logware.schedule.common.AuthException;
import jp.logware.schedule.common.CommonSession;
import jp.logware.schedule.common.CommonUtility;
import jp.logware.schedule.common.ConnectionPool;
import jp.logware.schedule.common.Param;
import jp.logware.schedule.common.Utility;
import jp.logware.schedule.form.schedule.EditScheduleActionForm;
import jp.logware.schedule.form.schedule.ListScheduleActionForm;
import jp.logware.schedule.form.schedule.ScheduleWeekActionForm;
import jp.logware.schedule.logic.schedule.EditScheduleLogic;
import jp.logware.schedule.logic.schedule.ScheduleWeekLogic;

/**
 * スケジュールグループ表示 アクションクラス
 *
 * @author Shigeru.Ishihama
 * @version 1.0
 */
public class ScheduleWeekAction extends Action {
	public ActionForward execute(ActionMapping mapping, ActionForm form, HttpServletRequest request, HttpServletResponse response) throws Exception {
		ConnectionPool connectionPool = ConnectionPool.getInstance(request);
		Connection dbConn = connectionPool.getConnection();
		try {
			HttpSession session = request.getSession(true);
			ScheduleWeekActionForm frm = (ScheduleWeekActionForm) form;
			System.out.println("ScheduleWeekAction:" + frm.getButton());

			ActionMessages messages = new ActionMessages();
			ActionErrors errors = new ActionErrors();
			CommonSession commonSession = (CommonSession) session.getAttribute("CommonSession");

			String forward = "error";
			request.setAttribute("ScheduleWeekForm", frm);

			if (commonSession == null) {
				throw new AuthException();

			} else if (frm.getButton() == null || frm.getButton().length() == 0) {
				throw new AuthException();

			} else if (frm.getButton().equals("lastWeek")) {
				ScheduleWeekActionForm f = doLast(dbConn, commonSession);
				request.setAttribute("ScheduleWeekForm", f);
				forward = "lastWeek";

			} else if (frm.getButton().equals("nextWeek")) {
				ScheduleWeekActionForm f = doNext(dbConn, commonSession);
				request.setAttribute("ScheduleWeekForm", f);
				forward = "nextWeek";

			} else if (frm.getButton().equals("new")) {
				EditScheduleActionForm f = doNew(commonSession, frm);
				request.setAttribute("EditScheduleForm", f);
				forward = "new";

			} else if (frm.getButton().equals("time")) {
				EditScheduleActionForm f = doTime(dbConn, commonSession, frm);
				request.setAttribute("EditScheduleForm", f);
				forward = "time";

			} else if (frm.getButton().equals("schedule")) {
				ListScheduleActionForm f = doSchedule(dbConn, commonSession, frm);
				request.setAttribute("ListScheduleForm", f);
				forward = "schedule";

			} else {
				throw new AuthException();
			}

			saveMessages(request, messages);
			request.setAttribute(Globals.ERROR_KEY, errors);

			return mapping.findForward(forward);

		} catch (Exception e) {
			e.printStackTrace();
			throw e;

		} finally {
			connectionPool.releaseConnection(dbConn);
		}
	}

	/**
	 * 前週
	 * @param dbConn
	 * @param commonSession
	 * @return
	 * @throws Exception
	 */
	private ScheduleWeekActionForm doLast(Connection dbConn, CommonSession commonSession) throws Exception {
		ScheduleWeekLogic logic = new ScheduleWeekLogic(dbConn);
		String userId = commonSession.getUserId();
		String viewDate = DateUtility.addDay(Utility.getDate(commonSession.getViewDate()), -7);
		commonSession.setViewDate(SqlDateUtility.getSqlDate(viewDate));
		commonSession.setViewMonthDisp(CommonUtility.getViewDate(viewDate));
		commonSession.setViewDateDisp(CommonUtility.getViewDay(viewDate));
		commonSession.setNewLinkString(CommonUtility.getNewLinkStringWeekSchedule(userId, viewDate));
		ScheduleWeekActionForm f = logic.getForm(userId, viewDate, commonSession);
		return f;
	}

	/**
	 * 次週
	 * @param dbConn
	 * @param commonSession
	 * @return
	 * @throws Exception
	 */
	private ScheduleWeekActionForm doNext(Connection dbConn, CommonSession commonSession) throws Exception {
		ScheduleWeekLogic logic = new ScheduleWeekLogic(dbConn);
		String userId = commonSession.getUserId();
		String viewDate = DateUtility.addDay(Utility.getDate(commonSession.getViewDate()), 7);
		commonSession.setViewDate(SqlDateUtility.getSqlDate(viewDate));
		commonSession.setViewMonthDisp(CommonUtility.getViewDate(viewDate));
		commonSession.setViewDateDisp(CommonUtility.getViewDay(viewDate));
		commonSession.setNewLinkString(CommonUtility.getNewLinkStringWeekSchedule(userId, viewDate));
		ScheduleWeekActionForm f = logic.getForm(userId, viewDate, commonSession);
		return f;
	}

	/**
	 * 新規追加
	 * @param dbConn
	 * @param frm
	 * @param commonSession
	 * @return
	 * @throws Exception
	 */
	private EditScheduleActionForm doNew(CommonSession commonSession, ScheduleWeekActionForm frm) throws Exception {
		String userId = frm.getUserId();
		String viewDate = frm.getViewDate();
		commonSession.setViewUserId(userId);
		commonSession.setViewDate(SqlDateUtility.getSqlDate(viewDate));
		commonSession.setViewMonthDisp(CommonUtility.getViewDate(viewDate));
		commonSession.setViewDateDisp(CommonUtility.getViewDay(viewDate));
		commonSession.setEditMode(true);
		commonSession.setViaList(Param.MODE_OFF);

		EditScheduleActionForm f = new EditScheduleActionForm();
		f.setUserId(commonSession.getViewUserId());
		f.setUserName(commonSession.getViewUserName());
		f.setViewDate(CommonUtility.getDateString(commonSession.getViewDate()));
		f.setViewMode(Param.MODE_NEW);
		return f;
	}

	/**
	 * 編集画面へ
	 * @param dbConn
	 * @param frm
	 * @return
	 * @throws Exception
	 */
	private EditScheduleActionForm doTime(Connection dbConn, CommonSession commonSession, ScheduleWeekActionForm frm) throws Exception {
		String userId = frm.getUserId();
		String viewDate = frm.getViewDate();
		commonSession.setViewDate(SqlDateUtility.getSqlDate(viewDate));
		commonSession.setViewMonthDisp(CommonUtility.getViewDate(viewDate));
		commonSession.setViewDateDisp(CommonUtility.getViewDay(viewDate));
		if (commonSession.getUserId().equals(frm.getUserId())) {
			commonSession.setEditMode(true);
		} else {
			commonSession.setEditMode(false);
		}
		commonSession.setViaList(Param.MODE_OFF);

		EditScheduleLogic logic = new EditScheduleLogic(dbConn);
		EditScheduleActionForm f = logic.getEditForm(userId, viewDate, frm.getSeq());
		f.setViewMode(Param.MODE_EDIT);


		return f;
	}

	/**
	 * 編集
	 * @param dbConn
	 * @param frm
	 * @param commonSession
	 * @return
	 * @throws Exception
	 */
	private ListScheduleActionForm doSchedule(Connection dbConn, CommonSession commonSession, ScheduleWeekActionForm frm) throws Exception {
		String userId = frm.getUserId();
		String viewDate = frm.getViewDate();
		commonSession.setViewDate(SqlDateUtility.getSqlDate(viewDate));
		commonSession.setViewMonthDisp(CommonUtility.getViewDate(viewDate));
		commonSession.setViewDateDisp(CommonUtility.getViewDay(viewDate));
		commonSession.setViaList(Param.MODE_ON);

		EditScheduleLogic logic = new EditScheduleLogic(dbConn);
		ListScheduleActionForm f = logic.getListForm(userId, viewDate);
		return f;
	}
}
