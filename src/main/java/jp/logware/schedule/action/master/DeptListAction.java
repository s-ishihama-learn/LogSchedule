package jp.logware.schedule.action.master;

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

import jp.logware.schedule.common.AuthException;
import jp.logware.schedule.common.CommonSession;
import jp.logware.schedule.common.ConnectionPool;
import jp.logware.schedule.form.master.DeptEditActionForm;
import jp.logware.schedule.form.master.DeptListActionForm;
import jp.logware.schedule.logic.master.DeptLogic;

/**
 * 所属一覧 アクションクラス
 *
 * @author Shigeru.Ishihama
 * @version 1.0
 */
public class DeptListAction extends Action {
	public ActionForward execute(ActionMapping mapping, ActionForm form, HttpServletRequest request, HttpServletResponse response) throws Exception {
		ConnectionPool connectionPool = ConnectionPool.getInstance(request);
		Connection dbConn = connectionPool.getConnection();
		try {
			HttpSession session = request.getSession(true);
			DeptListActionForm frm = (DeptListActionForm) form;
			System.out.println("DeptListAction:" + frm.getButton());

			ActionMessages messages = new ActionMessages();
			ActionErrors errors = new ActionErrors();
			CommonSession commonSession = (CommonSession) session.getAttribute("CommonSession");

			String forward = "error";
			request.setAttribute("DeptListForm", frm);

			if (commonSession == null) {
				throw new AuthException();

			} else if (frm.getButton() == null || frm.getButton().length() == 0) {
				throw new AuthException();

			} else if (frm.getButton().equals("new")) {
				DeptEditActionForm f = doNew(dbConn);
				request.setAttribute("DeptEditForm", f);
				forward = "new";

			} else if (frm.getButton().equals("name")) {
				DeptEditActionForm f = doName(dbConn, frm);
				request.setAttribute("DeptEditForm", f);
				forward = "name";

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
	 * 新規登録へ
	 * @param dbConn
	 * @return
	 * @throws Exception
	 */
	private DeptEditActionForm doNew(Connection dbConn) throws Exception {
		DeptLogic logic = new DeptLogic(dbConn);
		String deptCode = "";
		DeptEditActionForm f = logic.getEditForm(deptCode);
		f.setViewMode("1");
		return f;
	}

	/**
	 * 編集画面へ
	 * @param dbConn
	 * @param frm
	 * @return
	 * @throws Exception
	 */
	private DeptEditActionForm doName(Connection dbConn, DeptListActionForm frm) throws Exception {
		DeptLogic logic = new DeptLogic(dbConn);
		String deptCode = frm.getDeptCode();
		DeptEditActionForm f = logic.getEditForm(deptCode);
		f.setViewMode("2");
		return f;
	}
}
