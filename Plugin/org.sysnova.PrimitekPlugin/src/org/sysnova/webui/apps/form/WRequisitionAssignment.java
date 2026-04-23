/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2006 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/

/************************************************************************
 * 																		*
 * @work- This form is for creating summary requisition .               *
 *                                                                      *	
 * 								                                        *
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0      02-06-2018								        *
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;
import java.util.Date;

import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;
import org.adempiere.webui.AdempiereWebUI;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Datebox;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;

//import org.adempiere.exceptions.ValueChangeEvent;
//import org.adempiere.exceptions.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.Lookup;
import org.compiere.model.MActivity;
import org.compiere.model.MAttachment;
import org.compiere.model.MBPartner;
import org.compiere.model.MCharge;
import org.compiere.model.MElementValue;
import org.compiere.model.MInvoice;
import org.compiere.model.MLocator;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MProduct;
import org.compiere.model.MRefList;
import org.compiere.model.MRequisition;
import org.compiere.model.MRequisitionLine;
import org.compiere.model.MRole;
import org.compiere.model.MSalesRegion;
import org.compiere.model.MUOM;
import org.compiere.model.MUser;
import org.compiere.model.MWarehouse;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.util.Util;
import org.compiere.util.ValueNamePair;
import org.compiere.wf.MWFProcess;
import org.compiere.wf.MWorkflow;
import org.sysnova.general.model.GeneralQueryCode;
import org.sysnova.model.MRequisitionExt;
import org.sysnova.model.MRequisitionLineExt;
import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.InputEvent;
import org.zkoss.zk.ui.event.UploadEvent;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Radio;

public class WRequisitionAssignment extends CustomViewFormFactory
		implements IFormController, EventListener, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	public ADForm getForm() {
		return form;
	}

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WRequisitionForm.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();

	String versionNo = "v 1.1.1 2011/03/21";
	private VerticalBox selectionPanel = new VerticalBox();
	int AD_User_ID = 0;
	int AD_UserTo_ID = 0;
	Row LeaveColRow = null;

	private Groupbox grpSelectProd = new Groupbox();
	Panel ReqListPanel = new Panel();

	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow = null;

	Panel assignedEmpListPanel = new Panel();

	Grid assignedEmpLayout = new Grid();
	Rows assignedEmpRows = assignedEmpLayout.newRows();
	Row assignedEmpRow = null;

	private ArrayList m_selectionList = new ArrayList();
	ArrayList RequisitionLineListData = new ArrayList();

	Date datefrom = null;
	Date dateto = null;
	private String info = "";

	Trx trx = null;

	Label dateDocLabel = new Label("Document Date");
	private WDateEditor dateDocField = new WDateEditor("dateDoc", true, false, true, null);

	Label dateRequiredLabel = new Label("Date Required");
	private WDateEditor dateRequiredField = new WDateEditor("dateRequired", true, false, true, null);

	private Label orgLabel = new Label("Organization");
	private WTableDirEditor orgField;
	private Label orgFieldLabel = new Label("");

	private Label assigntoLabel = new Label("Assign To");
	private WTableDirEditor assigntoField;

	private Label typeLabel = new Label("Type");
	private Listbox docTypeField = new Listbox();
	int c_doctype_id = 0;

	private Label dateRangeLabel = new Label("Date Range");
	private Datebox dateFrom = new Datebox();
	private Datebox dateTo = new Datebox();

	private Label loginUserLabel = new Label("User");
	private WTableDirEditor loginUserField;

	private int AD_Org_ID = 0;
	int m_Warehouse_ID = 0;
	int m_priceList_ID = 0;

	private Label priorityLabel = new Label("Priority");
	private Listbox priorityField = new Listbox();
	int priority_ID = 0;

	private Label locationLabel = new Label("Location");
	private Listbox locationField = new Listbox();
	int location_ID = 0;

	DecimalFormat df = new DecimalFormat("#,###.00");
	private Button addProductbtn = new Button("Select Product");

	int record_ID = 0;

	// private WTableDirEditor productSearch = null;

	private Label AmountLabel = new Label("Amount");
	private WNumberEditor AmountField = new WNumberEditor("Amount", false, false, true, DisplayType.Amount, "");

	Label dateRequiredLabel1 = new Label("Date Required (Line)");
	private WDateEditor dateRequiredField1 = new WDateEditor("dateRequired1", true, false, true, null);

	private Groupbox grpProductPanel = new Groupbox();
	Panel productListPanel = new Panel();

	ArrayList daterequiredList = new ArrayList();

	private Label statusLabel = new Label("Status");
	private Listbox statusField = new Listbox();
	private int status_ID = 0;

	// ==========by ayesha
	ArrayList reqLabelList = new ArrayList();

	ArrayList prPrintList = new ArrayList();
	ArrayList reqLineAssignUserList = new ArrayList();
	ArrayList reqLineDeliveryDateList = new ArrayList();
	ArrayList reqLineReAssignUserList = new ArrayList();
	ArrayList poPrintList = new ArrayList();
	ArrayList PRLineClsList = new ArrayList();
	ArrayList poViewList = new ArrayList();

	String assignedValidationcode = "";
	MLookup assigneduserL = null;

	Panel HeaderPanel = new Panel();
	Grid entryPanelLayout = new Grid();
	Rows productRows1 = entryPanelLayout.newRows();
	Row productColRow1 = null;

	int statusNo = 0;
	ArrayList reqLineAssignDateList = new ArrayList();
	private Label POcreatedlbl = new Label("PO Created");
	// private Checkbox pocreated = new Checkbox();
	// boolean ispocreated = false;
	int po_statusNo = 0;
	private Listbox POcreatedField = new Listbox();

	private Label PRLabel = new Label("Requisition");
	private WTableDirEditor PRSearch = null;
	int M_Requisition_ID = 0;

	Label activityLabel1 = new Label("Cost Center");
	private Listbox activityField1 = new Listbox();
	int Segment_ID = 0;
	// ================
	private Label subCategoryTypeLabel = new Label("Category");
	private WTableDirEditor subCategoryTypeField = null;
	int sub_M_Product_Category_ID = 0;
	// ================

	public WRequisitionAssignment() {
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createMainPanel();
			createSelectionPanel();
			status_ID = 2;
			addReqList();
			getRequisitionLineData();

			for (int i = 0; i < RequisitionLineListData.size(); i++) {
				ArrayList ln = (ArrayList) RequisitionLineListData.get(i);
				display_Line(ln, i + 1);

			}
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	int login_user_ID = 0;
	GeneralQueryCode gq = null;

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		gq = new GeneralQueryCode();
		int AD_Column_ID = 0;
		int ref_ID = 0;

		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		// MLookup userL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 212,
		// DisplayType.TableDir);
		String validationcode = "AD_User.isActive ='Y' and AD_User.AD_User_ID > 0 " + " and AD_User.AD_User_ID in ("
				+ " select distinct urole.AD_User_ID\n" + "from AD_Role role\n"
				+ "join AD_User_Roles urole on (urole.AD_Role_ID = role.AD_Role_ID)\n"
				+ "where (role.name like 'Purchase%' or role.name like 'Procurement%') and role.isactive='Y'" + ") " + ""; //role.name ='Purchase Department'
		assignedValidationcode = "AD_User.isActive ='Y' and AD_User.AD_User_ID > 0 " + " and AD_User.AD_User_ID in ("
				+ " select distinct urole.AD_User_ID\n" + "from AD_Role role\n"
				+ "join AD_User_Roles urole on (urole.AD_Role_ID = role.AD_Role_ID)\n"
				+ "where (role.name like 'Purchase%' or role.name like 'Procurement%') and role.isactive='Y'" + ") " + ""; //role.name ='Purchase Department'

		assigneduserL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 212, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "AD_User_ID", 110, false, assignedValidationcode);

		MLookup userL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 212, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "AD_User_ID", 110, false, validationcode);
		assigntoField = new WTableDirEditor("AD_UserTo_ID", false, false, true, userL);
		assigntoField.addValueChangeListener(this);
		assigntoField.actionRefresh();

		// MLookup loginUserL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 212,
		// DisplayType.TableDir);
		validationcode = "AD_User.isActive ='Y' and AD_User.C_BPartner_ID > 0 " + " and AD_User.C_BPartner_ID in ("
				+ " select distinct bp.C_BPartner_ID\n" + "from C_BPartner bp\n"
				+ " where bp.isactive='Y' and bp.isemployee ='Y' " + ") " + "";
		MLookup loginUserL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 212, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "AD_User_ID", 110, false, validationcode);
		loginUserField = new WTableDirEditor("AD_User_ID", false, false, true, loginUserL);
		loginUserField.addValueChangeListener(this);

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		login_user_ID = Env.getAD_User_ID(Env.getCtx());

		validationcode =
				/*
				 * " M_Requisition.M_Requisition_ID in "+ " (Select distinct   Requision_ID "+
				 * "From " + "( " + "SELECT   ln.m_requisition_ID as Requision_ID, documentno "
				 * + "    ,ln.m_requisitionline_ID " + "from     M_Requisition rq " +
				 * "    Join M_RequisitionLine  ln on (rq.M_Requisition_ID=ln.M_Requisition_ID) "
				 * +
				 * "    left join c_orderline oln  on(ln.c_orderline_id = oln.c_orderline_id) "
				 * +
				 * "    left join c_orderline orln  on(ln.M_RequisitionLine_id = orln.M_RequisitionLine_id) "
				 * + "where     rq.AD_Client_ID="+AD_Client_ID+"" +
				 * " and rq.AD_Org_ID = @org_ID@  " + "  and rq.docstatus in ('CO','CL') " +
				 * " and ln.isactive ='Y' " + " and ln.ad_userto_id = "+login_user_ID+
				 * " Group by ln.m_requisition_ID, documentno,ln.m_requisitionline_ID " +
				 * " Having (ln.qty) > coalesce(sum(coalesce(oln.qtyordered,0)+coalesce(orln.qtyordered,0)),0)  "
				 * + ""+ ")pp ) " +
				 * " and    M_Requisition.M_Requisition_ID not in (@rlistvalue@)" +
				 * " and M_Requisition.M_Requisition_ID in (" + " select M_Requisition_ID " +
				 * "from M_RequisitionLine " //+ "from M_Requisition " +
				 * " where ad_userto_id ="+login_user_ID + ") "
				 */
				"";

		AD_Column_ID = gq.getColumnID("M_Requisition", "M_Requisition_ID");
		Env.setContext(Env.getCtx(), form.getWindowNo(), "rlistvalue", "0");
		Env.setContext(Env.getCtx(), form.getWindowNo(), "org_ID", AD_Org_ID);
		MLookup RequisitionL = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID /* C_bpartner.C_bpartner_ID */,
				DisplayType.Table, Env.getLanguage(Env.getCtx()), "M_Requisition_ID", 0 /* C_BPartner Customers */,
				false, validationcode);
		PRSearch = new WTableDirEditor("M_Requisition_ID", true, false, true, RequisitionL);
		PRSearch.addValueChangeListener(this);
		PRSearch.actionRefresh();
		PRSearch.getComponent().addEventListener(Events.ON_CLICK, this);
		PRSearch.getComponent().addEventListener(Events.ON_CHANGING, this);
		PRSearch.getComponent().setAutocomplete(false);
		PRSearch.getComponent().setIconSclass("z-icon-search");

		AD_Column_ID = gq.getColumnID("M_Product_Category", "M_Product_Category_ID");
		ref_ID = 0; // gq.getReference("M_Product_Category"); // 173
		String ValidationCode = " M_Product_Category.isActive = 'Y'   ";
		MLookup pp = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "M_Product_Category_ID", ref_ID, false, ValidationCode);
		subCategoryTypeField = new WTableDirEditor("M_Product_Category_ID", true, false, true, pp);
		subCategoryTypeField.addValueChangeListener(this);
		subCategoryTypeField.getComponent().addEventListener(Events.ON_CHANGING, this);
		subCategoryTypeField.getComponent().setAutocomplete(false);
		subCategoryTypeField.getComponent().setIconSclass("z-icon-search");
	}

	private void createMainPanel() {
		grpSelectionPanel.setStyle("height:20%;width:100%; left:0%; top:0%; overflow:auto; position:absolute;"); // background:#FAF0E6;
		form.appendChild(grpSelectionPanel);

		Caption caption = new Caption("Requisition Assignment Line");
		grpSelectProd.appendChild(caption);
		grpSelectProd.setVisible(true);
		grpSelectProd.setStyle("height:70%;overflow:auto;top:20%;position:absolute;width:100%");
		form.appendChild(grpSelectProd);

		confirmPanel.setStyle("height:10%;width:94%;top:93%;left:0%;position:absolute");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
	}

	private void createSelectionPanel() {
		Caption caption = new Caption("Requisition Assignment");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background-color :#E6E6FA");

		row1.appendCellChild(orgLabel, 1);
		orgLabel.setStyle("font-weight:bold");
		row1.appendCellChild(orgField.getComponent(), 3);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		/// orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);

		MOrg org = new MOrg(Env.getCtx(), AD_Org_ID, null);
		orgFieldLabel.setValue(org.getName());

		// doc type
		/*
		 * KeyNamePair[] docTypeKeyNamePair = getDocType(); docTypeField.setRows(1);
		 * docTypeField.setMold("select"); docTypeField.setName("type"); for (int i = 0;
		 * i < docTypeKeyNamePair.length; i++) {
		 * docTypeField.appendItem(docTypeKeyNamePair[i].getName(),
		 * docTypeKeyNamePair[i]); if(docTypeKeyNamePair!=null &&
		 * docTypeKeyNamePair.length ==2) { if(docTypeKeyNamePair[i].getKey() !=-1 &&
		 * c_doctype_id <=0 ) { docTypeField.setSelectedIndex(1);
		 * c_doctype_id=docTypeKeyNamePair[i].getKey(); } } }
		 * row1.appendCellChild(typeLabel,1); typeLabel.setStyle("font-weight:bold");
		 * row1.appendCellChild(docTypeField,2);
		 * docTypeField.addEventListener(Events.ON_SELECT, this);
		 * ZKUpdateUtil.setWidth(docTypeField, "100%");
		 */
		// priority
		row1.appendCellChild(priorityLabel, 1);
		priorityLabel.setStyle("font-weight:bold");
		priorityField.setRows(1);
		priorityField.setMold("select");
		priorityField.setName("type");
		KeyNamePair[] priorityKeyNamePair = getPriorityList();
		priorityField.setRows(1);
		priorityField.setMold("select");
		// priorityField.setWidth("98%");
		ZKUpdateUtil.setWidth(priorityField, "100%");
		for (int i = 0; i < priorityKeyNamePair.length; i++) {
			priorityField.appendItem(priorityKeyNamePair[i].getName(), priorityKeyNamePair[i]);
		}
		priorityField.setEnabled(true);
		priorityField.addActionListener(this);
		row1.appendCellChild(priorityField, 2);

		// Date Range
		dateRangeLabel.setStyle("font-weight: bold");
		row1.appendCellChild(dateRangeLabel, 1);
		Hbox hbox = new Hbox();
		hbox.appendChild(dateFrom);
		hbox.appendChild(dateTo);
		row1.appendCellChild(hbox, 3);
		dateFrom.addEventListener(Events.ON_CHANGE, this);
		dateTo.addEventListener(Events.ON_CHANGE, this);

		// first day
		Calendar c = Calendar.getInstance(); // this takes current date
		c.set(Calendar.DAY_OF_MONTH, 1);
		dateFrom.setValue(new Timestamp(c.getTimeInMillis()));

		// last day
		c.set(Calendar.DAY_OF_MONTH, c.getActualMaximum(Calendar.DAY_OF_MONTH));
		dateTo.setValue(new Timestamp(c.getTimeInMillis()));
		//

		statusLabel.setStyle("font-weight: bold");
		statusField.setRows(1);
		statusField.setMold("select");
		statusField.setName("Status");
		KeyNamePair[] shiftPair = null;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add(new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "Assigned"));// Own Vehicle"));
		list.add(new KeyNamePair(2, "Not Assigned"));
		KeyNamePair[] retValue = new KeyNamePair[list.size()];
		list.toArray(retValue);
		shiftPair = retValue;
		for (int i = 0; i < shiftPair.length; i++) {
			statusField.appendItem(shiftPair[i].getName(), shiftPair[i]);
		}
		statusField.setSelectedIndex(2);
		row1.appendCellChild(statusLabel, 1);
		row1.appendCellChild(statusField, 1);
		statusField.addActionListener(this);
		statusField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(statusField, "100%"); // login user
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background-color :#E6E6FA");

		row1.appendCellChild(loginUserLabel, 1);
		loginUserLabel.setStyle("font-weight:bold");
		row1.appendCellChild(loginUserField.getComponent(), 3);
		ZKUpdateUtil.setWidth(loginUserField.getComponent(), "100%");
		loginUserField.setValue(AD_User_ID);
		MUser loginuser = new MUser(Env.getCtx(), AD_User_ID, null);
		loginUserField.setValue(loginuser.getName());

		// location
		row1.appendCellChild(locationLabel, 1);
		locationLabel.setStyle("font-weight:bold");
		locationField.setRows(1);
		locationField.setMold("select");
		locationField.setName("type");
		KeyNamePair[] locationKeyNamePair = getLocation();
		locationField.setRows(1);
		locationField.setMold("select");
		ZKUpdateUtil.setWidth(locationField, "100%");
		for (int i = 0; i < locationKeyNamePair.length; i++) {
			locationField.appendItem(locationKeyNamePair[i].getName(), locationKeyNamePair[i]);
		}
		locationField.setEnabled(true);
		locationField.addActionListener(this);
		row1.appendCellChild(locationField, 2);

		// Assign to user
		row1.appendCellChild(assigntoLabel, 1);
		assigntoLabel.setStyle("font-weight:bold");
		row1.appendCellChild(assigntoField.getComponent(), 3);
		ZKUpdateUtil.setWidth(assigntoField.getComponent(), "100%");
		assigntoField.setValue(AD_UserTo_ID);
		MUser usertoassign = new MUser(Env.getCtx(), AD_UserTo_ID, null);
		assigntoField.setValue(usertoassign.getName());

		row1.appendCellChild(POcreatedlbl, 1);
		POcreatedlbl.setStyle("font-weight:bold");

		POcreatedField.setRows(1);
		POcreatedField.setMold("select");
		POcreatedField.setName("Status");
		shiftPair = null;
		list = new ArrayList<KeyNamePair>();
		list.add(new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "All"));// Own Vehicle"));
		list.add(new KeyNamePair(2, "PO Created"));
		list.add(new KeyNamePair(3, "Pending"));// Own Vehicle"));
		retValue = new KeyNamePair[list.size()];
		list.toArray(retValue);
		shiftPair = retValue;
		for (int i = 0; i < shiftPair.length; i++) {
			POcreatedField.appendItem(shiftPair[i].getName(), shiftPair[i]);
		}
		// POcreatedField.setSelectedIndex(2);
		row1.appendCellChild(POcreatedField, 1);
		POcreatedField.addActionListener(this);
		POcreatedField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(POcreatedField, "100%"); // login user

		// row1.appendCellChild(pocreated,1);
		// pocreated.addEventListener(Events.ON_CLICK, this);
		// pocreated.addActionListener(this);

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background-color :#E6E6FA");

		PRLabel.setStyle("font-weight: bold");
		row1.appendCellChild(PRLabel, 1);
		row1.appendCellChild(PRSearch.getComponent(), 3);
		ZKUpdateUtil.setHflex(PRSearch.getComponent(), "true");

		row1.appendCellChild(subCategoryTypeLabel, 1);
		subCategoryTypeLabel.setStyle("font-weight:bold");
		row1.appendCellChild(subCategoryTypeField.getComponent(), 4);
		ZKUpdateUtil.setWidth(subCategoryTypeField.getComponent(), "100%");

		row1.appendCellChild(activityLabel1, 1);
		activityLabel1.setStyle("font-weight:bold");
		activityField1.setRows(1);
		activityField1.setMold("select");
		activityField1.setName("type");
		KeyNamePair[] aListKeyNamePair = getActivity();
		// activityField.setWidth("150px");
		ZKUpdateUtil.setWidth(activityField1, "100%");
		for (int i = 0; i < aListKeyNamePair.length; i++) {

			activityField1.appendItem(aListKeyNamePair[i].getName(), aListKeyNamePair[i]);
		}
		activityField1.setEnabled(true);
		activityField1.addActionListener(this);
		row1.appendCellChild(activityField1, 2);

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);

		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);
	}

	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();

		if (((String) name).equals("AD_Org_ID")) {
			if (value == "" || value == null) {
				AD_Org_ID = 0;
			} else {
				AD_Org_ID = Integer.parseInt(("" + value));
			}
			getFilteredData();
		} else if (((String) name).equals("AD_User_ID")) {
			if (value == "" || value == null) {
				AD_User_ID = 0;
			} else {
				AD_User_ID = Integer.parseInt(("" + value));
			}
			getFilteredData();
		} else if (((String) name).equals("AD_UserTo_ID")) {
			AD_UserTo_ID = 0;

			if (source == assigntoField) {
				if (value == "" || value == null) {
					AD_UserTo_ID = 0;
				} else {
					AD_UserTo_ID = Integer.parseInt(("" + value));
				}
				getFilteredData();
			} else {

			}

		} else if (((String) name).equals("M_Requisition_ID")) {
			M_Requisition_ID = 0;
			if (value != null)
				M_Requisition_ID = Integer.parseInt(("" + value));
			else
				M_Requisition_ID = 0;
			getFilteredData();

		} else if (source == subCategoryTypeField) {
			sub_M_Product_Category_ID = 0;
			if (value != null) {
				sub_M_Product_Category_ID = Integer.parseInt(("" + value));
			}
			getFilteredData();
		}

		if (reqLineDeliveryDateList.contains(source)) {
			if (value != null) {
				int loc = reqLineDeliveryDateList.indexOf(source);
				WDateEditor dateDlvField = (WDateEditor) reqLineDeliveryDateList.get(loc);
				Timestamp datedlvr = (Timestamp) dateDlvField.getValue();
				Timestamp now = new Timestamp(System.currentTimeMillis());
				now = Util.removeTime(now);

				if (datedlvr.before(now)) {
					ArrayList ln = (ArrayList) RequisitionLineListData.get(loc);
					String requisitionno = (String) ln.get(4);
					dateDlvField.setValue(null);
					FDialog.error(m_WindowNo, form, "Error",
							"Delivery Date should be greater than or equal to today for Requisition: " + requisitionno);
					return;
				}
			}
		}
	}

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();
		if (source == locationField) {
			location_ID = 0;
			ListItem listitemWareHouse = locationField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;

			if (listitemWareHouse != null) {
				wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
				location_ID = Integer.valueOf(wareHouseFieldvalue + "").intValue();
			}
			getFilteredData();
		} else if (source == activityField1) {
			Segment_ID = 0;
			ListItem listPeriod = activityField1.getSelectedItem();
			Object levelFieldValue = null;
			KeyNamePair levelFieldKeyNamePair = null;
			if (listPeriod != null) {
				levelFieldKeyNamePair = (KeyNamePair) listPeriod.getValue();
				levelFieldValue = levelFieldKeyNamePair.getKey();
				Segment_ID = Integer.valueOf(levelFieldValue + "").intValue();
			}
			getFilteredData();
		} else if (source == statusField) {
			status_ID = 0;
			ListItem listitemWareHouse = statusField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;

			if (listitemWareHouse != null) {
				wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
				status_ID = Integer.valueOf(wareHouseFieldvalue + "").intValue();
			}
			getFilteredData();
		}

		else if (source == PRSearch.getComponent()) {

			if (e.getName().equals(Events.ON_CHANGING)) {

				Lookup lookup = PRSearch.getLookup();
				InputEvent inputEvent = (InputEvent) e;
				String v = ((InputEvent) e).getValue();
				v = v.toLowerCase();
				if (inputEvent.getStart() > 0) {
					{
						if (!Util.isEmpty(v)) {

							if (PRSearch.getComponent().getItemCount() > 0)
								PRSearch.getComponent().removeAllItems();

							PRSearch.getComponent().appendItem(" ", -1);

							int size = lookup.getSize();
							for (int i = 0; i < size; i++) {
								Object obj = lookup.getElementAt(i);
								if (obj instanceof KeyNamePair) {

									KeyNamePair lookupKNPair = (KeyNamePair) obj;
									boolean match = false;
									match = obj.toString().toLowerCase().contains(v);
									if (match) {
										PRSearch.getComponent().appendItem(
												lookupKNPair.getName().length() == 0 ? " " : lookupKNPair.getName(),
												lookupKNPair.getKey());

									}
								} else if (obj instanceof ValueNamePair) {
									ValueNamePair lookupKNPair = (ValueNamePair) obj;
									boolean match = false;
									match = obj.toString().toLowerCase().contains(v);
									if (match) {
										PRSearch.getComponent().appendItem(
												lookupKNPair.getName().length() == 0 ? " " : lookupKNPair.getName(),
												lookupKNPair.getValue());
									}
								} else if (obj instanceof MLocator) {
									MLocator lookupKNPair = (MLocator) obj;
									boolean match = false;
									match = obj.toString().toLowerCase().contains(v);
									if (match) {
										PRSearch.getComponent().appendItem(
												lookupKNPair.getValue().length() == 0 ? " " : lookupKNPair.getValue(),
												lookupKNPair.getM_Locator_ID());

									}
								}
							}

						} else {
							if (PRSearch.getComponent().getItemCount() > 0)
								PRSearch.getComponent().removeAllItems();

							PRSearch.getComponent().appendItem(" ", -1);

							int size = lookup.getSize();
							for (int i = 0; i < size; i++) {
								Object obj = lookup.getElementAt(i);
								if (obj instanceof KeyNamePair) {

									KeyNamePair lookupKNPair = (KeyNamePair) obj;
									boolean match = false;
									PRSearch.getComponent().appendItem(
											lookupKNPair.getName().length() == 0 ? " " : lookupKNPair.getName(),
											lookupKNPair.getKey());

								} else if (obj instanceof ValueNamePair) {
									ValueNamePair lookupKNPair = (ValueNamePair) obj;
									boolean match = false;
									PRSearch.getComponent().appendItem(
											lookupKNPair.getName().length() == 0 ? " " : lookupKNPair.getName(),
											lookupKNPair.getValue());

								} else if (obj instanceof MLocator) {
									MLocator lookupKNPair = (MLocator) obj;
									boolean match = false;
									PRSearch.getComponent().appendItem(
											lookupKNPair.getValue().length() == 0 ? " " : lookupKNPair.getValue(),
											lookupKNPair.getM_Locator_ID());
								}
							}
						}
					}
				}

				if (Util.isEmpty(v)) {

					if (PRSearch.getComponent().getItemCount() > 0)
						PRSearch.getComponent().removeAllItems();

					PRSearch.getComponent().appendItem(" ", -1);

					int size = lookup.getSize();
					for (int i = 0; i < size; i++) {
						Object obj = lookup.getElementAt(i);
						if (obj instanceof KeyNamePair) {

							KeyNamePair lookupKNPair = (KeyNamePair) obj;
							boolean match = false;
							PRSearch.getComponent().appendItem(
									lookupKNPair.getName().length() == 0 ? " " : lookupKNPair.getName(),
									lookupKNPair.getKey());

						} else if (obj instanceof ValueNamePair) {
							ValueNamePair lookupKNPair = (ValueNamePair) obj;
							boolean match = false;
							PRSearch.getComponent().appendItem(
									lookupKNPair.getName().length() == 0 ? " " : lookupKNPair.getName(),
									lookupKNPair.getValue());

						} else if (obj instanceof MLocator) {
							MLocator lookupKNPair = (MLocator) obj;
							boolean match = false;
							PRSearch.getComponent().appendItem(
									lookupKNPair.getValue().length() == 0 ? " " : lookupKNPair.getValue(),
									lookupKNPair.getM_Locator_ID());
						}
					}

				}
			}
		} else if (source == ldocNo) {

			orderBy = "ldocNo";
			getFilteredData();

			if (ldocNo_asc == 0)
				ldocNo_asc = 1;
			else
				ldocNo_asc = 0;
		} else if (source == lrcvDate) {

			orderBy = "lrcvDate";
			getFilteredData();

			if (lrcvDate_asc == 0)
				lrcvDate_asc = 1;
			else
				lrcvDate_asc = 0;
		}

		else if (source == priorityField) {
			priority_ID = 0;
			ListItem listitemWareHouse = priorityField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;

			if (listitemWareHouse != null) {
				wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
				priority_ID = Integer.valueOf(wareHouseFieldvalue + "").intValue();
			}
			getFilteredData();
		}
		/*
		 * else if(source == pocreated) { getFilteredData(); }
		 */
		else if (source == POcreatedField) {
			po_statusNo = 0;
			ListItem listitemWareHouse = POcreatedField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;

			if (listitemWareHouse != null) {
				wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
				po_statusNo = Integer.valueOf(wareHouseFieldvalue + "").intValue();
			}
			getFilteredData();
		} else if (source == docTypeField) {
			c_doctype_id = 0;
			ListItem listitemWareHouse = docTypeField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;

			if (listitemWareHouse != null) {
				wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
				c_doctype_id = Integer.valueOf(wareHouseFieldvalue + "").intValue();
			}
			getFilteredData();

		} else if (source == dateFrom) {
			datefrom = dateFrom.getValue();
			getFilteredData();
		} else if (source == dateTo) {
			if (dateTo.getValue() != null) {
				dateto = dateTo.getValue();
				getFilteredData();
			}
		} else if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			// enableOK();
		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			isCheck();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		}

		// =============by ayesha

		else if (source instanceof Label) {
			for (int i = 0; i < RequisitionLineListData.size(); i++) {

				ArrayList ln = (ArrayList) RequisitionLineListData.get(i);
				int M_Requisition_ID = (Integer) ln.get(0);

				Label clickLabel = (Label) reqLabelList.get(i);

				if (source == clickLabel) {

					if (M_Requisition_ID > 0) {
						WReqLineView reqLineView = new WReqLineView(m_WindowNo, M_Requisition_ID, null);
						reqLineView.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {
							public void onEvent(Event event) throws Exception {
							}
						});
					}
				}
			}
		}

		else if (prPrintList.contains(source)) {

			int loc = prPrintList.indexOf(source);

			ArrayList ln = (ArrayList) RequisitionLineListData.get(loc);
			int M_Requisition_ID = (Integer) ln.get(0);
			MRequisition req = new MRequisition(Env.getCtx(), M_Requisition_ID, null);

			WAskPrintOption poView = new WAskPrintOption(m_WindowNo, M_Requisition_ID, null);
			poView.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {
				public void onEvent(Event event) throws Exception {

				}
			});

			
//			 try { FDialog.ask(m_WindowNo, form,"",msg, new Callback<Boolean>() {
//			
//			 @Override public void onCallback(Boolean result) { if(result) {
//			 //if(print1.isSelected()) {
//			printReport(M_Requisition_ID,"Purchase Requisition"); 
//				// }
//			 else if(print2.isSelected()) {
//				 printReport(M_Requisition_ID, "Purchase Requisition (W/O Amount)"); } else {
//			  FDialog.error(m_WindowNo, form, "Error", "Select Report to print."); return;
//			  } } else{
//			  
//			  } } }); } catch (Exception e1) {
//			  
//			  }


		} else if (PRLineClsList.contains(source)) {

			int loc = PRLineClsList.indexOf(source);
			ArrayList ln = (ArrayList) RequisitionLineListData.get(loc);
			int M_Requisition_ID = (Integer) ln.get(0);
			MRequisition req = new MRequisition(Env.getCtx(), M_Requisition_ID, null);

			String msg = " Do you want to close selected Requisition " + req.getDocumentNo() + " ?";
			try {
				FDialog.ask(m_WindowNo, form, "", msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							closeRequisition(M_Requisition_ID);
						} else {

						}
					}

				});
			} catch (Exception e1) {

			}
		} else if (poViewList.contains(source)) {

			int loc = poViewList.indexOf(source);
			ArrayList ln = (ArrayList) RequisitionLineListData.get(loc);
			int M_Requisition_ID = (Integer) ln.get(0);
			if (M_Requisition_ID > 0) {
				WPOInfoView poView = new WPOInfoView(m_WindowNo, M_Requisition_ID, null);
				poView.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {
					public void onEvent(Event event) throws Exception {
					}
				});
			}
		}
		// end
	}

	private void closeRequisition(int M_Requisition_ID) {
		boolean iscommit = true;
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("closeRequisition"), true);
			trx.start();

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
			} else { // Transaction is not active
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null) {
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, form, info + "<br>" + "Data Not Save");
				return;
			}

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
				//
				MRequisition req = new MRequisition(Env.getCtx(), M_Requisition_ID, get_TrxName());

				boolean isProcessed = req.processIt(req.DOCACTION_Close);
				if (isProcessed && iscommit != false) {
					boolean isInvSave = req.save();
					if (!isInvSave) {
						iscommit = false;
						info = info + "\n<font color=red size=3>Error : Payment  Not Saved.\n";
					} else {
						info = info + "\nPayment: " + req.getDocumentNo() + " Saved.\n";

					}
				} else {
					iscommit = false;
					info = info + "\n<font color=red size=3>Error : Requisition :" + req.getDocumentNo()
							+ " noty closed.\n";
				}

				//
				if (iscommit == true) {

					trx.commit();
					FDialog.info(m_WindowNo, form, "info", info);

				} else {
					iscommit = false;
					info = info + "Error. Rolled Back ";
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
						FDialog.info(m_WindowNo, form, "info", info + e1.getMessage());
					}
				}

			} else { // Transaction is not active

				// =========For Log
				iscommit = false;
				info = info + "Error. Rolled Back ";
				SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
				Date date = new Date();

				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>";
			}
		} catch (Exception e) {

			iscommit = false;
			info = info + "Error. Rolled Back ";

			// =========For Log
			SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
			Date date = new Date();

			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}
			System.out.println("Role backed ");
			info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>" + e.getMessage();
		} finally {
			if (trx != null)
				trx.close();
			trx = null;
			if (iscommit) {
				FDialog.info(m_WindowNo, form, "info", info);
			} else {
				FDialog.error(m_WindowNo, form, "Error", info);
			}
		}

	}

	Label ldocNo = new Label("Document No");
	Label lrcvDate = new Label("Receive Date");
	int ldocNo_asc = 0;
	int lrcvDate_asc = 0;
	String orderBy = null;

	public void addReqList() {

		if (m_selectionList.size() != 0) {
			m_selectionList.clear();
		}
		if (ReqListPanel != null) {
			ReqListPanel.getChildren().clear();
		}
		if (productRow != null) {
			productRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		// ==========
		if (productColRow1 != null) {
			productColRow1.getChildren().clear();
		}
		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}
		// end

		daterequiredList.clear();
		// =================
		reqLabelList.clear();
		prPrintList.clear();
		reqLineAssignUserList.clear();
		reqLineDeliveryDateList.clear();
		reqLineAssignDateList.clear();
		poPrintList.clear();
		reqLineReAssignUserList.clear();
		PRLineClsList.clear();
		poViewList.clear();
		// =================

		productColRow1 = productRows1.newRow();
		productColRow1.setStyle("border-width:0.1px;background-color :#ADD8E6");

		// LeaveColRow = productRows.newRow();
		// LeaveColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t = new Label("Select");
		t.setStyle("font-weight:bold");
		productColRow1.appendCellChild(t, 1);

		t = new Label("SL No.");
		t.setStyle("font-weight:bold");
		productColRow1.appendCellChild(t, 1);

		t = new Label("Print");
		t.setStyle("font-weight:bold");
		productColRow1.appendCellChild(t, 2);

		lrcvDate = new Label("Requisition Date");
		lrcvDate.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		lrcvDate.addEventListener(Events.ON_CLICK, this);
		productColRow1.appendCellChild(lrcvDate, 2);

		ldocNo = new Label("Requisition No");
		ldocNo.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		ldocNo.addEventListener(Events.ON_CLICK, this);
		productColRow1.appendCellChild(ldocNo, 3);
		// t.setStyle("font-weight:bold;text-align:center");
		// productColRow1.appendCellChild(t,3);

		t = new Label("Category");
		t.setStyle("font-weight:bold");
		productColRow1.appendCellChild(t, 3);

		t = new Label("Organization");
		t.setStyle("font-weight:bold");
		productColRow1.appendCellChild(t, 3);

		t = new Label("Date Required");
		t.setStyle("font-weight:bold");
		productColRow1.appendCellChild(t, 2);

		t = new Label("User");
		t.setStyle("font-weight:bold");
		productColRow1.appendCellChild(t, 2);

		if (status_ID == 0) {
			t = new Label("Status");
			t.setStyle("font-weight:bold");
			productColRow1.appendCellChild(t, 2);
		}

		t = new Label("SCM Assigned");
		t.setStyle("font-weight:bold;color: #FB2C36");
		productColRow1.appendCellChild(t, 3);

		if (status_ID == 1) {

			t = new Label("Assigned Date");
			t.setStyle("font-weight:bold");
			productColRow1.appendCellChild(t, 3);
		}

		t = new Label("Delivery Date");
		t.setStyle("font-weight:bold");
		productColRow1.appendCellChild(t, 3);

		t = new Label("Priority");
		t.setStyle("font-weight:bold");
		productColRow1.appendCellChild(t, 1);

		t = new Label("PO No");
		t.setStyle("font-weight:bold");
		// productColRow1.appendCellChild(t,2);

		t = new Label("PO Amount");
		t.setStyle("font-weight:bold");
		// productColRow1.appendCellChild(t,2);

		t = new Label("PO Print");
		t.setStyle("font-weight:bold");
		// productColRow1.appendCellChild(t,2);

		t = new Label("Re-Assigned");
		t.setStyle("font-weight:bold;text-align:center");
		// productColRow1.appendCellChild(t, 3);

		t = new Label("PO No");
		t.setStyle("font-weight:bold;text-align:center");
		productColRow1.appendCellChild(t, 2);

		t = new Label("Close");
		t.setStyle("font-weight:bold;text-align:center");
		productColRow1.appendCellChild(t, 2);

		grpSelectProd.setVisible(true);

		// ========for extra panel
		HeaderPanel.appendChild(entryPanelLayout);
		HeaderPanel.setStyle("height:33px;width:99.5%;");
		grpSelectProd.appendChild(HeaderPanel);
		// end

		grpSelectProd.appendChild(ReqListPanel);
		ReqListPanel.setStyle("height:90%; width:100%; overflow:auto");
		ReqListPanel.appendChild(productLayout);
		ReqListPanel.setVisible(true);
		productLayout.setVisible(true);
		form.appendChild(grpSelectProd);
	}

	private void display_Line(ArrayList line, int ln) {
		DecimalFormat df = new DecimalFormat("#,###.00");
		productRow = productRows.newRow();
		if (ln % 2 == 0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");

		int M_Requisition_ID = (Integer) line.get(0);
		String orgname = (String) line.get(1);
		String doctypename = (String) line.get(2);
		String loginuser = (String) line.get(3);
		String requisitionno = (String) line.get(4);
		String datedoc = (String) line.get(5);
		String daterequired = (String) line.get(6);
		String priority = (String) line.get(7);
		String location = (String) line.get(8);
		BigDecimal amount = (BigDecimal) line.get(9);
		String docstatus = (String) line.get(10);
		String status = (String) line.get(11);
		// int M_RequisitionLine_ID = (Integer) line.get(12);

		Checkbox cb = new Checkbox();
		cb.setEnabled(true);
		cb.addActionListener(this);
		cb.setSelected(false);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1);

		productRow.appendCellChild(new Label("" + ln), 1);

		MRequisitionExt req = new MRequisitionExt(Env.getCtx(), M_Requisition_ID, null);
		// MRequisitionLineExt reqline= new MRequisitionLineExt(Env.getCtx(),
		// M_RequisitionLine_ID, null);

		Button addBtn1 = new Button("Print");
		String tooltiptext = "Print PR Report .";
		addBtn1.setTooltiptext(tooltiptext);
		addBtn1.addEventListener(Events.ON_CLICK, this);
		// addBtn1.setStyle("height: 20px; width:70px; left:01px; color:
		// red;font-weight:bold");
		addBtn1.setEnabled(false);
		productRow.appendCellChild(addBtn1, 2);
		ZKUpdateUtil.setWidth(addBtn1, "100%");
		prPrintList.add(addBtn1);

		productRow.appendCellChild(new Label("" + datedoc), 2);

		Label t = new Label(requisitionno);
		t.setStyle("font-weight: bold");
		productRow.appendCellChild(t, 3);
		// ===========by ayesha
		t.addEventListener(Events.ON_CLICK, this);
		t.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color: blue");
		reqLabelList.add(t);
		// end

		MRequisitionLine reqline = req.getLines()[0];

		if (reqline.getM_Product().getM_Product_Category_ID() > 0)
			t = new Label(reqline.getM_Product().getM_Product_Category().getName());
		else
			t = new Label("");
		productRow.appendCellChild(t, 3);

		productRow.appendCellChild(new Label(orgname), 3);

		productRow.appendCellChild(new Label("" + daterequired), 2);

		if (req.getAD_User().getC_BPartner().getName() != null)
			loginuser = req.getAD_User().getC_BPartner().getName();
		productRow.appendCellChild(new Label(loginuser), 2);

		t = new Label(status);
		if (status.equals("Assigned")) {
			// cb.setEnabled(false);
			t.setStyle("font-weight: bold; color: green");
		} else {
			t.setStyle("font-weight: bold; color: red");
		}
		if (status_ID == 0) {
			productRow.appendCellChild(t, 2);// docstatus
		}

		WTableDirEditor assigntoField = new WTableDirEditor("AD_UserTo_ID", false, false, true, assigneduserL);
		// assigntoField.actionRefresh();
		if (req.getAD_UserTo_ID() > 0) {
			MUser usr = new MUser(Env.getCtx(), req.getAD_UserTo_ID(), null);
			if (usr.getC_BPartner().getName() != null)
				t = new Label("" + usr.getC_BPartner().getName());
			else
				t = new Label("" + usr.getName());
			productRow.appendCellChild(t, 3);// assigned to
			assigntoField.setValue(usr.get_ID());
		} else {
			assigntoField.addValueChangeListener(this);

			productRow.appendCellChild(assigntoField.getComponent(), 3);
			ZKUpdateUtil.setWidth(assigntoField.getComponent(), "100%");

		}
		assigntoField.setReadWrite(false);
		reqLineAssignUserList.add(assigntoField);

		WDateEditor dateassignedField = new WDateEditor("dateassignedField", true, false, true, null);
		if (req.getAssignDate() != null)
			dateassignedField.setValue(req.getAssignDate());
		if (status_ID == 1) {
			productRow.appendCellChild(dateassignedField.getComponent(), 3);
		}
		dateassignedField.setReadWrite(false);
		reqLineAssignDateList.add(dateassignedField);

		WDateEditor dateDlvField = new WDateEditor("dateDlvField", true, false, true, null);
		productRow.appendCellChild(dateDlvField.getComponent(), 3);
		if (req.getDeliveryDate() != null)
			dateDlvField.setValue(req.getDeliveryDate());
		reqLineDeliveryDateList.add(dateDlvField);
		dateDlvField.addValueChangeListener(this);
		productRow.appendCellChild(new Label(priority), 1);

		// productRow.appendCellChild(new Label(""),2);
		// productRow.appendCellChild(new Label(""),2);

		addBtn1 = new Button("Print");
		tooltiptext = "Print PO Report .";
		addBtn1.setTooltiptext(tooltiptext);
		addBtn1.addEventListener(Events.ON_CLICK, this);
		addBtn1.setStyle("height: 20px; width:70px; left:01px; color: red;font-weight:bold");
		addBtn1.setEnabled(false);
		// productRow.appendCellChild(addBtn1,2);
		ZKUpdateUtil.setWidth(addBtn1, "100%");
		poPrintList.add(addBtn1);

		WTableDirEditor rassigntoField = new WTableDirEditor("AD_UserTo_ID", false, false, true, assigneduserL);
		rassigntoField.addValueChangeListener(this);
		// rassigntoField.actionRefresh();
		// productRow.appendCellChild(rassigntoField.getComponent(), 3);
		reqLineReAssignUserList.add(rassigntoField);
		ZKUpdateUtil.setWidth(rassigntoField.getComponent(), "100%");
		rassigntoField.setReadWrite(false);

		addBtn1 = new Button("View");
		tooltiptext = "View PO Info .";
		addBtn1.setTooltiptext(tooltiptext);
		addBtn1.addEventListener(Events.ON_CLICK, this);
		// addBtn1.setStyle("height: 20px; width:70px; left:01px; color:
		// red;font-weight:bold");
		addBtn1.setEnabled(false);
		productRow.appendCellChild(addBtn1, 2);
		ZKUpdateUtil.setWidth(addBtn1, "100%");
		poViewList.add(addBtn1);

		String sql = "SELECT  coalesce(oln.c_orderline_ID,orln.c_orderline_ID,0)  " + "from     M_RequisitionLine ln"
				+ "   left join c_orderline oln  on(ln.c_orderline_id = oln.c_orderline_id)"
				+ "  left join c_orderline orln  on(ln.M_RequisitionLine_id = orln.M_RequisitionLine_id) "
				+ "	where  ln.M_Requisition_ID = " + M_Requisition_ID
				+ "    and coalesce(oln.c_orderline_ID,orln.c_orderline_ID,0)  > 0  " + "  ";

		int rec_ID = DB.getSQLValue(null, sql);
		if (rec_ID > 0) {
			addBtn1.setStyle(" color: green;font-weight:bold");
			dateDlvField.setReadWrite(false);
		}

		addBtn1 = new Button("Close");
		addBtn1.setTooltiptext(tooltiptext);
		addBtn1.addEventListener(Events.ON_CLICK, this);
		addBtn1.setStyle("height: 20px; width:70px; left:01px; color: red;font-weight:bold");
		addBtn1.setEnabled(false);
		productRow.appendCellChild(addBtn1, 2);
		ZKUpdateUtil.setWidth(addBtn1, "100%");
		PRLineClsList.add(addBtn1);

		if (!reqline.isActive()) {
			cb.setSelected(false);
			cb.setEnabled(false);
			dateDlvField.setReadWrite(false);
		}
	}

	/**
	 * Get Array of getDocType
	 * 
	 * @return DocType
	 */
	private KeyNamePair[] getDocType() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "" + "SELECT C_Doctype_ID,name  FROM  C_Doctype  " + " WHERE  isActive='Y' "
				+ " and docbasetype='POR' " + " and name not in('Bill Checking') " + " and AD_Client_ID=" + AD_Client_ID
				+ " ORDER BY name"; // 17 June 09

		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "C_Doctype", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getDocType

	/**
	 * Get Array of getDocType
	 * 
	 * @return DocType
	 */
	private KeyNamePair[] getPriorityList() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "SELECT value,name FROM AD_Ref_List WHERE AD_Reference_ID=154 and isActive='Y'";

		return DB.getKeyNamePairs(sql, true);

	} // getDocType

	private KeyNamePair[] getLocation() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		boolean isaccess = false;
		String sql1 = "select User2_ID from T_Location where " + "isactive ='Y' and ad_user_id=" + AD_User_ID
				+ " and ad_org_ID = " + AD_Org_ID;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		try {
			pstmt1 = DB.prepareStatement(sql1, null);
			rs1 = pstmt1.executeQuery();
			if (rs1.next()) {
				isaccess = true;
			}
			rs1.close();
			pstmt1.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, "getWarehouses", ex);
		} finally {
			DB.close(rs1, pstmt1);
			rs1 = null;
			pstmt1 = null;
		}

		String extq = "";
		if (isaccess) {

			extq = " and C_ElementValue_ID in( select User2_ID  " + "      from  T_Location where  isactive ='Y' "
					+ "and AD_User_ID =    " + AD_User_ID + "" + " and ad_org_ID = " + AD_Org_ID + " ) ";
		}

		String sql = "Select C_ElementValue_ID,name from C_ElementValue \n" + // value||'-'||
				"where C_ElementValue.IsActive='Y' AND C_ElementValue.IsSummary='N' \n"
				+ "AND C_ElementValue.C_Element_ID IN (SELECT C_Element_ID FROM C_AcctSchema_Element ase "
				+ " WHERE ase.ElementType='U2' AND ase.AD_Client_ID=" + AD_Client_ID + ") " + extq;

		return DB.getKeyNamePairs(sql, true);

	} // getDocType

	private void isCheck() {
		if (AD_UserTo_ID <= 0) {
			// FDialog.error(m_WindowNo, form, "Error", "Please Select Assign To.");
			// return;
		}

		if (RequisitionLineListData != null && RequisitionLineListData.size() > 0) {

		} else {
			FDialog.error(m_WindowNo, form, "Error", "No Data found.");
			return;
		}

		boolean isselected = false;
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				isselected = true;

				ArrayList ln = (ArrayList) RequisitionLineListData.get(i);
				int M_Requisition_ID = (Integer) ln.get(0);

				MRequisitionExt req = new MRequisitionExt(Env.getCtx(), M_Requisition_ID, null);
				WTableDirEditor assUser = (WTableDirEditor) reqLineAssignUserList.get(i);
				int assignedto_ID = 0;
				if (assUser.getValue() != null)
					assignedto_ID = (Integer) assUser.getValue();

				if (assignedto_ID <= 0) {
					FDialog.error(m_WindowNo, form, "Error",
							"Please Select Assign To" + " for Requisition   [" + req.getDocumentNo() + "] " + ".");
					return;
				} else {

					if (req.getAD_UserTo_ID() > 0) {
						WTableDirEditor assUser2 = (WTableDirEditor) reqLineReAssignUserList.get(i);
						assignedto_ID = 0;
						if (assUser2.getValue() != null)
							assignedto_ID = (Integer) assUser2.getValue();

						if (assignedto_ID <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "Please Select Assign To" + " for Requisition   ["
									+ req.getDocumentNo() + "] " + ".");
							return;
						}
					}
				}

				if (assignedto_ID > 0) {
					boolean isokay = isPORemaingOfReq(M_Requisition_ID);
					if (isokay) {
						FDialog.error(m_WindowNo, form, "Error",
								"PO already created " + " for Requisition   [" + req.getDocumentNo() + "] " + ".");
						return;
					}
				}
 				//
				WDateEditor dateDlvField = (WDateEditor) reqLineDeliveryDateList.get(i);
				Timestamp datedlvr = (Timestamp) dateDlvField.getValue();
				Timestamp now = new Timestamp(System.currentTimeMillis());
				now = Util.removeTime(now);

				if (datedlvr.before(now)) {
 					FDialog.error(m_WindowNo, form, "Error", "Delivery Date should be greater than or equal to today for Requisition: "+req.getDocumentNo());
					return;
				}
				//
			}
		}

		if (!isselected) {
			FDialog.error(m_WindowNo, form, "Error", "No Record Selected.");
			return;
		}

		try {
			FDialog.ask(m_WindowNo, form, "Want To Assign", "", new Callback<Boolean>() {

				@Override
				public void onCallback(Boolean result) {
					if (result) {
						cmd_save();
					} else {
					}
				}
			});
		} catch (Exception e) {
		}
	}

	private boolean isPORemaingOfReq(int m_Requisition_ID) {
		boolean isokay = false;

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "  Select 1 " + "From " + "( " + "SELECT   ln.m_requisition_ID as Requision_ID, documentno "
				+ "    ,ln.m_requisitionline_ID " + "from     M_Requisition rq "
				+ "    Join M_RequisitionLine  ln on (rq.M_Requisition_ID=ln.M_Requisition_ID) "
				+ "    left join c_orderline oln  on(ln.c_orderline_id = oln.c_orderline_id) "
				+ "    left join c_orderline orln  on(ln.M_RequisitionLine_id = orln.M_RequisitionLine_id) "
				+ "where     rq.AD_Client_ID=" + AD_Client_ID + "" + " and rq.m_requisition_ID =  " + m_Requisition_ID
				// + " and rq.AD_Org_ID = "+AD_Org_ID
				+ "  and rq.docstatus in ('CO','CL') "
				+ " Group by ln.m_requisition_ID, documentno,ln.m_requisitionline_ID "
				+ "Having coalesce(sum(coalesce(oln.qtyordered,0)+coalesce(orln.qtyordered,0)),0) >0   " + "" + ")pp ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				isokay = true;

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return isokay;
	}

	private void cmd_save() {
		Boolean IsCommit = true;
		info = "";
		record_ID = 0;
		String reqNo = "";
		/// Timestamp DateDoc=(Timestamp)dateDocField.getValue();
		/// Timestamp DateReq=(Timestamp)dateRequiredField.getValue();
		try {
			trx = Trx.get(Trx.createTrxName("WRequisitionAssignForm"), true);
			System.out.println("WRequisitionAssignmentForm.java=====trx.getTrxName()::" + trx.getTrxName());
			System.out.println("IsTransaction Active: " + trx.isActive());
			trx.start();

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
			} else { // Transaction is not active
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null) {
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, form, info + "<br>" + "Data Not Save");
				return;
			}

			if (trx.isActive()) {
				if (m_selectionList != null && m_selectionList.size() > 0) {

					for (int i = 0; i < m_selectionList.size(); i++) {
						if (!isSelectionSelected(m_selectionList.get(i))) {
							continue;
						}
						ArrayList ln = (ArrayList) RequisitionLineListData.get(i);
						int M_Requisition_ID = (Integer) ln.get(0);
						MRequisitionExt req = new MRequisitionExt(Env.getCtx(), M_Requisition_ID, get_TrxName());

						int assignedto_ID = 0;
						if (req.getAD_UserTo_ID() > 0) {

							WTableDirEditor assUser2 = (WTableDirEditor) reqLineReAssignUserList.get(i);
							assignedto_ID = 0;
							if (assUser2.getValue() != null)
								assignedto_ID = (Integer) assUser2.getValue();

							if (assignedto_ID > 0)
								req.setAD_UserTo_ID(assignedto_ID);

						} else {

							WTableDirEditor assUser = (WTableDirEditor) reqLineAssignUserList.get(i);
							if (assUser.getValue() != null)
								assignedto_ID = (Integer) assUser.getValue();

							if (assignedto_ID > 0)
								req.setAD_UserTo_ID(assignedto_ID);
						}

						WDateEditor dateDlvField = (WDateEditor) reqLineDeliveryDateList.get(i);
						Timestamp dateDlv = (Timestamp) dateDlvField.getValue();
						req.setDeliveryDate(dateDlv);

						Timestamp now = new Timestamp(System.currentTimeMillis());
						req.setAssignDate(now);

						boolean rqSave = req.save();

						if (!rqSave) {
							info = info + " Requisition Line Not Saved.";
							IsCommit = false;
						} else {
							// reqNo=r.getDocumentNo();
						}
					}
					if (IsCommit == true) {
						trx.commit();
						getFilteredData();
						info = "Assigned Successfully. ";// Requisition No : "+reqNo;
						info = info + "<br>" + "<font color=blue face=verdana>Make sure your printer is ready."
								+ "</font><br><font size=2 face=verdana></n>";
					} else {
						System.out.println(":========Transaction rollbacking start=============");
						try {
							trx.rollback();
							info = info + " Transaction Rolled Back.Could not save.";
							FDialog.error(m_WindowNo, form, "Message", info);
						} catch (Exception e1) {
							System.out.println("trx Rollback Excep" + e1.getMessage());
						}
					}
				}
			} else { // Transaction is not active

				// =========For Log
				IsCommit = false;
				info = info + "Error. Rolled Back ";
				SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
				Date date = new Date();

				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>";
			}
		} catch (Exception e) {
			e.printStackTrace();
			try {
				trx.rollback();
				info = info + " Transaction Rolled Back.Could not save.";
				FDialog.error(m_WindowNo, form, "Message", info);
			} catch (Exception e1) {
				System.out.println("trx Rollback Excep" + e1.getMessage());
			}
			System.out.println("trx Rollback Excep" + e.getMessage());
		} finally {
			if (trx != null) {
				trx.close();
				trx = null;
			}
		}
	}

	private void cmd_selection(Object source) {
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (source == m_selectionList.get(i)) {
				boolean selected = isSelectionSelected(source);
				System.out.println(selected);

				Button prprint = (Button) prPrintList.get(i);
				prprint.setEnabled(selected);

				WTableDirEditor assUser = (WTableDirEditor) reqLineAssignUserList.get(i);
				assUser.setReadWrite(selected);
				assUser.actionRefresh();

				Button clsprint = (Button) PRLineClsList.get(i);
				clsprint.setEnabled(selected);

				Button poView = (Button) poViewList.get(i);
				ArrayList ln = (ArrayList) RequisitionLineListData.get(i);
				int M_Requisition_ID = (Integer) ln.get(0);
				MRequisitionExt req = new MRequisitionExt(Env.getCtx(), M_Requisition_ID, null);

				boolean isokay = isPORemaingOfReq(M_Requisition_ID);

				WTableDirEditor assUser2 = (WTableDirEditor) reqLineReAssignUserList.get(i);

				if (assUser.getValue() != null) {
					int assignedUsr_ID = req.getAD_UserTo_ID();
					if (assignedUsr_ID > 0) {
						assUser.setValue(assignedUsr_ID);
						assUser2.setReadWrite(selected);
						assUser2.actionRefresh();
					} else {
						assUser2.setReadWrite(false);
					}
				}

				WDateEditor dateDlvField = (WDateEditor) reqLineDeliveryDateList.get(i);
				dateDlvField.setReadWrite(selected);

				if (isokay) {
					assUser2.setReadWrite(false);
					poView.setEnabled(selected);
					dateDlvField.setReadWrite(false);
				} else {
					poView.setEnabled(false);
				}
			}
		}
	}

	private void clearAll() {
		addReqList();
	}

	/**
	 * Is Selection Selected
	 * 
	 * @param source CheckBox or RadioButton
	 * @return true if selected
	 */

	private boolean isSelectionSelected(Object source) {
		boolean retValue = false;

		if (source instanceof Checkbox)
			retValue = ((Checkbox) source).isChecked();
		else if (source instanceof Radio)
			retValue = ((Radio) source).isChecked();
		else
			log.log(Level.SEVERE, "Not valid - " + source);

		return retValue;
	} // isSelected

	private void getRequisitionLineData() {
		int cnt = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String ext = "";

		String fdate = null, tdate = null;
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		if (datefrom != null) {
			fdate = dateFormat.format(datefrom);
		}
		if (dateto != null) {
			tdate = dateFormat.format(dateto);
		}

		if (AD_Org_ID > 0)
			ext = ext + " and req.ad_org_id=" + AD_Org_ID + "";
		if (priority_ID > 0)
			ext = ext + " and priorityrule='" + priority_ID + "'";
		// if(c_doctype_id>0) doctype_ext=" and c_doctype_id="+c_doctype_id+"";
		if (location_ID > 0)
			ext = ext + " and user2_id=" + location_ID + "";
		if (AD_User_ID > 0)
			ext = ext + " and ad_user_id=" + AD_User_ID + "";
		if (datefrom != null && dateto != null)
			ext = ext + " and (datedoc between '" + fdate + "' and '" + tdate + "')";
		if (status_ID == 1) {
			statusNo = 1;
			ext = ext + " and coalesce(req.ad_userto_id,0) > 0 " + "";
		}
		if (status_ID == 2) {
			statusNo = 0;
			ext = ext + " and (coalesce(req.ad_userto_id,0) <= 0 or coalesce(req.ad_userto_id,0) = 0 ) "
					+ " and exists  " + " (Select 1 " + "From " + "( "
					+ "SELECT   ln.m_requisition_ID as Requision_ID, documentno " + "    ,ln.m_requisitionline_ID "
					+ "from     M_Requisition rq "
					+ "    Join M_RequisitionLine  ln on (rq.M_Requisition_ID=ln.M_Requisition_ID) "
					+ "    left join c_orderline oln  on(ln.c_orderline_id = oln.c_orderline_id) "
					+ "    left join c_orderline orln  on(ln.M_RequisitionLine_id = orln.M_RequisitionLine_id) "
					+ "where     rq.AD_Client_ID=" + AD_Client_ID + ""
					+ " and rq.m_requisition_id = req.m_requisition_id  " + "  and rq.docstatus in ('CO','CL') "
					+ "Group by ln.m_requisition_ID, documentno,ln.m_requisitionline_ID "
					+ "Having (ln.qty) > coalesce(sum(coalesce(oln.qtyordered,0)+coalesce(orln.qtyordered,0)),0)  " + ""
					+ ")pp ) " + "";
		}
		if (status_ID == 0) {
			statusNo = 0;
			ext = ext + " and (coalesce(req.ad_userto_id,0) <= 0 or coalesce(req.ad_userto_id,0) = 0 ) "
					+ " and exists " + " (Select 1 " + "From " + "( "
					+ "SELECT   ln.m_requisition_ID as Requision_ID, documentno " + "    ,ln.m_requisitionline_ID "
					+ "from     M_Requisition rq "
					+ "    Join M_RequisitionLine  ln on (rq.M_Requisition_ID=ln.M_Requisition_ID) "
					+ "    left join c_orderline oln  on(ln.c_orderline_id = oln.c_orderline_id) "
					+ "    left join c_orderline orln  on(ln.M_RequisitionLine_id = orln.M_RequisitionLine_id) "
					+ "where     rq.AD_Client_ID=" + AD_Client_ID + ""
					+ " and rq.m_requisition_id = req.m_requisition_id  " + "  and rq.docstatus in ('CO','CL') "
					+ "Group by ln.m_requisition_ID, documentno,ln.m_requisitionline_ID "
					+ "Having (ln.qty) > coalesce(sum(coalesce(oln.qtyordered,0)+coalesce(orln.qtyordered,0)),0)  " + ""
					+ ")pp ) " + "";

		}
		if (AD_UserTo_ID > 0) {
			ext = ext + " and coalesce(reqLine.ad_userto_id,0)  = " + AD_UserTo_ID + " ";
		}
		if (M_Requisition_ID > 0) {
			ext = ext + " and req.M_Requisition_ID = " + M_Requisition_ID;
		}

		if (Segment_ID > 0) {
			ext = ext
					+ " and exists (select 1 from M_RequisitionLine ln where ln.m_requisition_id = req.m_requisition_id "
					+ " and   ln.C_Activity_ID = " + Segment_ID + " )";
		}

		String sqlOrderBy = " ";

		if (orderBy != null && orderBy.equals("ldocNo")) {
			sqlOrderBy = " req.Documentno asc ";
			if (ldocNo_asc == 1)
				sqlOrderBy = " req.Documentno desc";
		} else if (orderBy != null && orderBy.equals("lrcvDate")) {
			sqlOrderBy = " req.DateDoc asc ";
			if (lrcvDate_asc == 1)
				sqlOrderBy = " req.DateDoc desc";
		} else
			sqlOrderBy = " req.DateDoc desc";

		// if(pocreated.isSelected()) {

		if (po_statusNo == 1) {
			ext = ext + "";
		}

		if (po_statusNo == 2) {

			ext = ext + " and exists " + " (Select Requision_ID " + "From " + "( "
					+ "SELECT   ln.m_requisition_ID as Requision_ID, documentno " + "    ,ln.m_requisitionline_ID "
					+ "from     M_Requisition rq "
					+ "    Join M_RequisitionLine  ln on (rq.M_Requisition_ID=ln.M_Requisition_ID) "
					+ "    left join c_orderline oln  on(ln.c_orderline_id = oln.c_orderline_id) "
					+ "    left join c_orderline orln  on(ln.M_RequisitionLine_id = orln.M_RequisitionLine_id) "
					+ "where     rq.AD_Client_ID=" + AD_Client_ID + ""
					+ " and rq.m_requisition_id = req.m_requisition_id  " + "  and rq.docstatus in ('CO','CL') "
					+ "Group by ln.m_requisition_ID, documentno,ln.m_requisitionline_ID "
					+ " having coalesce(sum(coalesce(oln.qtyordered,0)+coalesce(orln.qtyordered,0)),0) >0 " + ""
					+ ")pp ) " + "";
		}
		if (po_statusNo == 3) {

			ext = ext + " and not exists " + " (Select 1 " + "From " + "( "
					+ "SELECT   ln.m_requisition_ID as Requision_ID, documentno " + "    ,ln.m_requisitionline_ID "
					+ "from     M_Requisition rq "
					+ "    Join M_RequisitionLine  ln on (rq.M_Requisition_ID=ln.M_Requisition_ID) "
					+ "    left join c_orderline oln  on(ln.c_orderline_id = oln.c_orderline_id) "
					+ "    left join c_orderline orln  on(ln.M_RequisitionLine_id = orln.M_RequisitionLine_id) "
					+ "where     rq.AD_Client_ID=" + AD_Client_ID + ""
					+ " and rq.m_requisition_id = req.m_requisition_id  " + " and rq.docstatus in ('CO','CL') "
					+ "Group by ln.m_requisition_ID, documentno,ln.m_requisitionline_ID "
					+ " having coalesce(sum(coalesce(oln.qtyordered,0)+coalesce(orln.qtyordered,0)),0) >0 " + ""
					+ ")pp) " + "";
		}

		if (sub_M_Product_Category_ID > 0) {
			ext = ext
					+ " and exists (select 1 from M_RequisitionLine ln where ln.m_requisition_id = req.m_requisition_id and  exists (select 1 from m_product mp "
					+ " where mp.M_Product_Category_ID = " + sub_M_Product_Category_ID
					+ " and mp.M_Product_ID = ln.M_Product_ID ) )";
		}

		String sql = " SELECT req.m_requisition_id, \n"
				+ "(select name from ad_org where ad_org_id=req.ad_org_id) as orgname,\n"
				+ "(select name from c_doctype where c_doctype_id=req.c_doctype_id) as doctype,\n"
				+ "(select name from ad_user where ad_user_id=req.ad_user_id) as loginuser,\n"
				+ "(select name from AD_Ref_List where AD_Reference_ID=154 and value=priorityrule) as priority,\n"
				+ "(select name from C_ElementValue where C_ElementValue_id=req.user2_id) as location\n"
				+ ", case when coalesce(req.ad_userto_id,0) > 0 then 'Assigned' else 'Not Assigned' end"
				+ " from M_Requisition req " + " " 
				+ " where  req.AD_Client_ID=" + Env.getAD_Client_ID(Env.getCtx())
				+ " and exists (select 1 from m_requisitionline mrl where mrl.m_requisition_id = req.m_requisition_id "
				+ " 		and ( mrl.IsSendToProc ='Y' or  (  coalesce(mrl.QtyDelivered,0) > 0 ) ) )   "
				+ "  and docstatus in('CO')\n" + "" + ext;

		sql = sql + " order by " + sqlOrderBy;

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				// Vector v= new Vector();
				int requisition_id = rs.getInt(1);
				String orgname = rs.getString(2);
				String doctypename = rs.getString(3);
				String loginuser = rs.getString(4);
				String priority = rs.getString(5);
				String location = rs.getString(6);
				String assignment = rs.getString(7);

				// int requisitionline_id=rs.getInt(8);

				MRequisition req = new MRequisition(Env.getCtx(), requisition_id, null);
				ArrayList line = new ArrayList();
				line.add(requisition_id);
				line.add(orgname);
				line.add(doctypename);
				line.add(loginuser);
				line.add(req.getDocumentNo());
				SimpleDateFormat dateFormat1 = new SimpleDateFormat("dd/MM/yyyy");
				String docDate = dateFormat1.format(req.getDateDoc());
				String reqDate = dateFormat1.format(req.getDateRequired());
				line.add(docDate);
				line.add(reqDate);
				line.add(priority);
				line.add(location);
				line.add(req.getTotalLines());
				line.add(req.getDocStatus());
				line.add(assignment);
				// line.add(requisitionline_id); // 12

				RequisitionLineListData.add(line);
				cnt++;
				if (cnt >= 200) {
					break;
				}

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}

	private void getFilteredData() {
		statusNo = 0;
		RequisitionLineListData.clear();
		getRequisitionLineData();
		clearAll();
		for (int i = 0; i < RequisitionLineListData.size(); i++) {
			ArrayList ln = (ArrayList) RequisitionLineListData.get(i);
			display_Line(ln, i + 1);
		}
	}

	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;
	String trxName = Trx.createTrxName("printreport");

	public boolean printReport(int record_ID, String reportname) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID " + "FROM AD_Process "
				+ "WHERE Name='" + reportname + "'";
		;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);

			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			return false;
		}
		// System.out.println("test: ID: printed "+m_Name);
		if (m_Name == null)
			return false;

		MPInstance instance = null;
		try {
			instance = new MPInstance(Env.getCtx(), m_AD_Process_ID, 0);
		} catch (Exception e) {
			return false;
		}
		Boolean ok = instance.save();
		Boolean okpara = false;
		MPInstancePara para = null;
		if (ok) {
			para = new MPInstancePara(Env.getCtx(), instance.getAD_PInstance_ID(), 0);
			para.setParameterName("DocNO");
			// para.setP_Number(new BigDecimal(T_ProductionOrder_Trx_ID));
			// para.setP_String(documentno);
			// para.setInfo(documentno);
			// para.setP_String(documentno);
			// para.setInfo(M_Movement_ID);

			okpara = para.save();
			log.fine(para.toString());
		} else {
			return false;
		}
		if (!okpara)
			return false;
		m_pi = new WProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());
		m_pi.setRecord_ID(record_ID);

		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo, "AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName(trxName), true);
		pp.startProcess(Env.getCtx(), m_pi, trx1);
		trx1.commit();
		trx1.close();
		// System.out.println("test: ID: printed ");
		return true;
	} // init

	private KeyNamePair[] getActivity() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		boolean isaccess = false;
		String sql1 = "select C_Activity_ID from T_Segment " + "where isactive ='Y' and ad_user_id=" + login_user_ID
				+ " and ad_org_ID = " + AD_Org_ID;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		try {
			pstmt1 = DB.prepareStatement(sql1, null);
			// pstmt1.setInt(1, org.getKey());
			rs1 = pstmt1.executeQuery();

			if (rs1.next()) {
				isaccess = true;

			}
			rs1.close();
			pstmt1.close();

		} catch (SQLException ex) {
			log.log(Level.SEVERE, "getWarehouses", ex);
		} finally {
			DB.close(rs1, pstmt1);
			rs1 = null;
			pstmt1 = null;
		}

		String extq = "";
		if (isaccess) {

			extq = " and C_Activity_ID in( select C_Activity_ID  " + "      from  T_Segment where  isactive ='Y' "
					+ "and AD_User_ID =    " + login_user_ID + " and ad_org_ID = " + AD_Org_ID + " ) ";
		}

		String sql = "" + "SELECT C_Activity_ID,name " + " FROM  C_Activity  "
				+ " WHERE  isActive='Y' and AD_Client_ID=" + AD_Client_ID + " and (AD_Org_ID = " + AD_Org_ID
				+ " or AD_Org_ID=0)" + extq + " ORDER BY name";

		return DB.getKeyNamePairs(sql, true);
	}

	private String m_trxName = null;

	public void set_TrxName(String trxName) {
		m_trxName = trxName;
	} // setTrx

	public String get_TrxName() {
		return m_trxName;
	} // getTrx

}