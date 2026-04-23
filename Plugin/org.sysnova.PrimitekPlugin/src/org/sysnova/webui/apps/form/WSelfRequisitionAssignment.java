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

public class WSelfRequisitionAssignment extends CustomViewFormFactory implements IFormController, EventListener , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	public ADForm getForm() {
		return form;
	}
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WRequisitionForm.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();
		
	String versionNo="v 1.1.1 2011/03/21";
	private VerticalBox selectionPanel = new VerticalBox();
	int AD_User_ID = 0;
	int AD_UserTo_ID = 0;
	Row LeaveColRow=null;

	private Groupbox grpSelectProd = new Groupbox();
	Panel ReqListPanel = new Panel();
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow=null;
	
	Panel assignedEmpListPanel = new Panel();
	
	Grid assignedEmpLayout = new Grid();
	Rows assignedEmpRows = assignedEmpLayout.newRows();
	Row assignedEmpRow=null;
	
	private ArrayList m_selectionList = new ArrayList();
	ArrayList RequisitionLineListData = new ArrayList(); 
	
	Date datefrom=null;
	Date dateto=null;
	private String info="";

	Trx trx = null;

	Label dateDocLabel=new Label("Document Date");
	private WDateEditor dateDocField = new WDateEditor("dateDoc", true, false, true,null);
	
	Label dateRequiredLabel=new Label("Date Required");
	private WDateEditor dateRequiredField =new WDateEditor("dateRequired", true, false, true,null);
	
	private Label orgLabel = new Label("Organization");
	private WTableDirEditor orgField;
	private Label orgFieldLabel = new Label("");

	private Label assigntoLabel = new Label("Assign To");
	private WTableDirEditor assigntoField;

	private Label typeLabel = new Label("Type");
	private Listbox docTypeField =  new Listbox();
	int c_doctype_id = 0;
	
	private Label dateRangeLabel = new Label("Date Range");
	private Datebox dateFrom = new Datebox();
	private Datebox dateTo = new Datebox();
	
	
	 private Label loginUserLabel = new Label("User");
	 private WTableDirEditor loginUserField;
	 
	
	private int AD_Org_ID=0;
	int m_Warehouse_ID=0;
	int m_priceList_ID=0;

	private Label priorityLabel = new Label("Priority");
	private Listbox priorityField =  new Listbox();
	int priority_ID=0;

	
	private Label locationLabel = new Label("Location");
	private Listbox locationField =  new Listbox();
	int location_ID=0;
	
	DecimalFormat df = new DecimalFormat("#,###.00");
	private Button addProductbtn = new Button("Select Product");
	
	int record_ID=0;
	 
	//private WTableDirEditor productSearch = null;
	
	private Label AmountLabel = new Label("Amount");
	private WNumberEditor AmountField = new WNumberEditor("Amount", false, false, true, DisplayType.Amount, "");



	
	Label dateRequiredLabel1=new Label("Date Required (Line)");
	private WDateEditor dateRequiredField1 =new WDateEditor("dateRequired1", true, false, true,null);
	
	
	private Groupbox grpProductPanel = new Groupbox();
	Panel productListPanel = new Panel();
	
	ArrayList daterequiredList = new ArrayList();
	
	private Label statusLabel = new Label("Status");
	private Listbox statusField = new Listbox();
	private int status_ID =0;
	
	//==========by ayesha
	ArrayList reqLabelList = new ArrayList(); 

	ArrayList prPrintList = new ArrayList(); 
	ArrayList reqLineAssignUserList = new ArrayList(); 
	ArrayList reqLineDeliveryDateList = new ArrayList(); 
	ArrayList reqLineReAssignUserList = new ArrayList(); 
	ArrayList poPrintList = new ArrayList(); 
	ArrayList PRLineClsList = new ArrayList(); 
	
	String assignedValidationcode="";
	MLookup assigneduserL =null;
	
	Panel HeaderPanel = new Panel();
	Grid entryPanelLayout = new Grid();
	Rows productRows1 = entryPanelLayout.newRows();
	Row productColRow1 = null;
	//================
	private Label POcreatedlbl = new Label("PO Created");
//	private Checkbox pocreated = new Checkbox();
	//boolean ispocreated = false;
	int po_statusNo=0;
	private Listbox POcreatedField =  new Listbox();
	
	private Label PRLabel = new Label("Requisition");
	private WTableDirEditor PRSearch = null;
	int M_Requisition_ID=0;
	
	private Label prodLabel = new Label("Product");
	private WTableDirEditor productSearch = null;
	int prod_ID=0;
	
	ArrayList poViewList = new ArrayList(); 
	Label ldocNo = new Label("Document No");
	Label lrcvDate = new Label("Receive Date");
	Label lAssignDate = new Label("Assign Date");
	int ldocNo_asc=0;
	int lrcvDate_asc=0;
	int lAssignDate_asc=0;
	String orderBy = null;
	
	Label activityLabel1=new Label("Segment");
	private Listbox activityField1 = new Listbox();
	int Segment_ID=0;
	
	////////////////////////////////////
	
	public WSelfRequisitionAssignment()
	{
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createMainPanel ();
			createSelectionPanel();
			addReqList();
			getRequisitionLineData();
			for(int i= 0; i<RequisitionLineListData.size();i++) {
				ArrayList ln=(ArrayList)RequisitionLineListData.get(i);
				display_Line(ln, i+1);
				
			}
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}	
	}

	int login_AD_User_ID=0;
	private Label loginUserLabel1 = new Label("Login User");
	private Label loginUserLabel2 = new Label();
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		
		AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		//MLookup userL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 212, DisplayType.TableDir);
		String validationcode= "AD_User.isActive ='Y' and AD_User.AD_User_ID > 0 "
				+ " and AD_User.AD_User_ID in ("
				+ " select distinct urole.AD_User_ID\n"
				+ "from AD_Role role\n"
				+ "join AD_User_Roles urole on (urole.AD_Role_ID = role.AD_Role_ID)\n"
				+ "where role.name ='Purchase Department' and role.isactive='Y'"
				+ ") "
				+ "";
		assignedValidationcode= "AD_User.isActive ='Y' and AD_User.AD_User_ID > 0 "
				+ " and AD_User.AD_User_ID in ("
				+ " select distinct urole.AD_User_ID\n"
				+ "from AD_Role role\n"
				+ "join AD_User_Roles urole on (urole.AD_Role_ID = role.AD_Role_ID)\n"
				+ "where role.name ='Purchase Department' and role.isactive='Y'"
				+ ") "
				+ "";
		
		assigneduserL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 212 ,
				DisplayType.Table, Env.getLanguage(Env.getCtx()), "AD_User_ID", 110 ,
				false, assignedValidationcode);
		
		MLookup userL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 212 ,
					DisplayType.Table, Env.getLanguage(Env.getCtx()), "AD_User_ID", 110 ,
					false, validationcode);
		assigntoField = new WTableDirEditor ("AD_UserTo_ID", false, false, true, userL);
		assigntoField.addValueChangeListener(this);
		assigntoField.actionRefresh();
		
		
		//MLookup loginUserL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 212, DisplayType.TableDir);
		validationcode = "AD_User.isActive ='Y' and AD_User.C_BPartner_ID > 0 "
				+ " and AD_User.C_BPartner_ID in ("
				+ " select distinct bp.C_BPartner_ID\n"
				+ "from C_BPartner bp\n"
				+ " where bp.isactive='Y' and bp.isemployee ='Y' "
				+ ") "
				+ "";
		MLookup loginUserL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 212 ,
				DisplayType.Table, Env.getLanguage(Env.getCtx()), "AD_User_ID", 110 ,
				false, validationcode);
		loginUserField = new WTableDirEditor ("AD_User_ID", false, false, true, loginUserL);
		loginUserField.addValueChangeListener(this);
		
		 login_AD_User_ID=Env.getAD_User_ID(Env.getCtx());
		 
		 int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			int login_user_ID = Env.getAD_User_ID(Env.getCtx());
			
			validationcode= 
					/*
					" M_Requisition.M_Requisition_ID in "+
					" (Select distinct   Requision_ID "+
					"From " + 
					"( " + 
					"SELECT   ln.m_requisition_ID as Requision_ID, documentno " + 
					"    ,ln.m_requisitionline_ID " + 
					"from     M_Requisition rq " + 
					"    Join M_RequisitionLine  ln on (rq.M_Requisition_ID=ln.M_Requisition_ID) " + 
					"    left join c_orderline oln  on(ln.c_orderline_id = oln.c_orderline_id) " + 
					"    left join c_orderline orln  on(ln.M_RequisitionLine_id = orln.M_RequisitionLine_id) " + 
					"where     rq.AD_Client_ID="+AD_Client_ID+""
							+ " and rq.AD_Org_ID = @org_ID@  "
							+ "  and rq.docstatus in ('CO','CL') "
							+ " and ln.isactive ='Y' "
							+ " and ln.ad_userto_id = "+login_user_ID+
					" Group by ln.m_requisition_ID, documentno,ln.m_requisitionline_ID " + 
					" Having (ln.qty) > coalesce(sum(coalesce(oln.qtyordered,0)+coalesce(orln.qtyordered,0)),0)  "
					+ ""+
					")pp ) "
					+ " and    M_Requisition.M_Requisition_ID not in (@rlistvalue@)"
					+ " and M_Requisition.M_Requisition_ID in ("
					+ " select M_Requisition_ID "
					+ "from M_RequisitionLine " //+ "from M_Requisition "
					+ " where ad_userto_id ="+login_user_ID
					+ ") "
					*/
					 "";
			Env.setContext(Env.getCtx(), form.getWindowNo(), "rlistvalue", "0");
			Env.setContext(Env.getCtx(), form.getWindowNo(), "org_ID", AD_Org_ID);
			MLookup  RequisitionL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 11477 /* C_bpartner.C_bpartner_ID*/,
					DisplayType.Table, Env.getLanguage(Env.getCtx()), "M_Requisition_ID", 0 /* C_BPartner Customers */,
					false, validationcode);
			PRSearch= new WTableDirEditor("M_Requisition_ID", true, false, true,RequisitionL);
			PRSearch.addValueChangeListener(this);
			PRSearch.actionRefresh();
			PRSearch.getComponent().addEventListener(Events.ON_CLICK, this);
			
			PRSearch.getComponent().addEventListener(Events.ON_CHANGING, this); 
			PRSearch.getComponent().setAutocomplete(false);
			PRSearch.getComponent().setIconSclass("z-icon-search");
			
			
			int AD_Column_ID = 1402;       
			/* MLookup lookupProduct = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
			productSearch = new WSearchEditor("M_Product_ID", true, false, true, lookupProduct);
			productSearch.addValueChangeListener(this); */
			
			String ValidationCode  = " M_Product.isActive = 'Y' "
				//	+ " and M_Product. M_Product_Category_ID in (  select  M_Product_Category_ID from "
				//	+ "  M_Product_Category where lower(name) like '%finished goods%' ) "
					+ "";
			MLookup pp = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID /* C_BankAccount_ID.C_SalesRegion_ID*/,
					DisplayType.Table, Env.getLanguage(Env.getCtx()), "M_Product_ID", 1000017 /* C_BankAccount_ID Customers */,
					false, ValidationCode);
			productSearch= new WTableDirEditor("M_Product_ID", true, false, true, pp);
			productSearch.addValueChangeListener(this);
			productSearch.getComponent().addEventListener(Events.ON_CHANGING, this); 
			productSearch.getComponent().setAutocomplete(false);
			productSearch.getComponent().setIconSclass("z-icon-search");
	}
	
	private void createMainPanel ()
	{
		grpSelectionPanel.setStyle("height:25%;width:100%; left:0%; top:0%; overflow:auto; position:absolute;"); // background:#FAF0E6;
		form.appendChild(grpSelectionPanel);
	
		Caption caption = new Caption("Requisition Assignment Line");
		grpSelectProd.appendChild(caption);
		grpSelectProd.setVisible(true);
		grpSelectProd.setStyle("height:65%;overflow:auto;top:25%;position:absolute;width:100%");
		form.appendChild(grpSelectProd);
		
		confirmPanel.setStyle("height:10%;width:94%;top:93%;left:0%;position:absolute");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
	}
	private void createSelectionPanel ()
	{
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
		
		row1.appendCellChild(orgLabel,1);
		orgLabel.setStyle("font-weight:bold");
		row1.appendCellChild(orgField.getComponent(),3);
		ZKUpdateUtil.setWidth(orgField.getComponent(),"100%");
		///orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		
		MOrg org=new MOrg(Env.getCtx(),AD_Org_ID,null);
		orgFieldLabel.setValue(org.getName());
	
		//doc type		
		/*KeyNamePair[] docTypeKeyNamePair = getDocType();
		docTypeField.setRows(1);
		docTypeField.setMold("select");
		docTypeField.setName("type");
		for (int i = 0; i < docTypeKeyNamePair.length; i++)
		{
			docTypeField.appendItem(docTypeKeyNamePair[i].getName(), docTypeKeyNamePair[i]);
			if(docTypeKeyNamePair!=null && docTypeKeyNamePair.length ==2)
			{	
				if(docTypeKeyNamePair[i].getKey() !=-1 && c_doctype_id <=0 )
				{
					docTypeField.setSelectedIndex(1);
					c_doctype_id=docTypeKeyNamePair[i].getKey();
				}
			}
		}
		row1.appendCellChild(typeLabel,1);
		typeLabel.setStyle("font-weight:bold");
		row1.appendCellChild(docTypeField,2);
		docTypeField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(docTypeField, "100%");
		*/
		//priority
		row1.appendCellChild(priorityLabel,1);
		priorityLabel.setStyle("font-weight:bold");
		priorityField.setRows(1);
		priorityField.setMold("select");
		priorityField.setName("type");
		KeyNamePair[] priorityKeyNamePair = getPriorityList();
		priorityField.setRows(1);
		priorityField.setMold("select");
		//priorityField.setWidth("98%");
		ZKUpdateUtil.setWidth(priorityField, "100%");
		for (int i = 0; i < priorityKeyNamePair.length; i++)
		{
			priorityField.appendItem(priorityKeyNamePair[i].getName(), priorityKeyNamePair[i]);
		}
		priorityField.setEnabled(true);
		priorityField.addActionListener(this);
		row1.appendCellChild(priorityField,2);
		
		//Date Range
		dateRangeLabel.setStyle("font-weight: bold");
		row1.appendCellChild(dateRangeLabel, 1);
		Hbox hbox = new Hbox();
		hbox.appendChild(dateFrom);
		hbox.appendChild(dateTo);
		row1.appendCellChild(hbox, 3);
		dateFrom.addEventListener(Events.ON_CHANGE, this);
		dateTo.addEventListener(Events.ON_CHANGE, this);
		
		statusLabel.setStyle("font-weight: bold");
		statusField.setRows(1);
		statusField.setMold("select");
		statusField.setName("Status");
		KeyNamePair[] shiftPair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "Assigned"));//Own Vehicle"));
		list.add(new KeyNamePair(2, "Not Assigned"));
		KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
        shiftPair=retValue;
		for (int i = 0; i < shiftPair.length; i++)
		{
			statusField.appendItem(shiftPair[i].getName(), shiftPair[i]);
		}
		///row1.appendCellChild(statusLabel,1);
		//row1.appendCellChild(statusField,1);
		statusField.addActionListener(this);
		statusField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(statusField, "100%");		// login user
		
		
		row1.appendCellChild(loginUserLabel1,1);
		loginUserLabel1.setStyle("font-weight:bold");
		row1.appendCellChild(loginUserLabel2,1);
		if(login_AD_User_ID == 0){
			loginUserLabel2.setValue("System");
		}
		if(login_AD_User_ID > 0){
			MUser usr=new MUser(Env.getCtx(),login_AD_User_ID,null);
			loginUserLabel2.setValue(""+usr.getName());
		}	
		loginUserLabel1.setStyle("font-weight:bold;");
		
		
		row1=rows.newRow();
		row1.setStyle("border-width:0.1px;background-color :#E6E6FA");
		
		row1.appendCellChild(loginUserLabel,1);
		loginUserLabel.setStyle("font-weight:bold");
		row1.appendCellChild(loginUserField.getComponent(),3);
		ZKUpdateUtil.setWidth(loginUserField.getComponent(),"100%");
		loginUserField.setValue(AD_User_ID);
		MUser loginuser=new MUser(Env.getCtx(),AD_User_ID,null);
		loginUserField.setValue(loginuser.getName());
		
		//location
		row1.appendCellChild(locationLabel,1);
		locationLabel.setStyle("font-weight:bold");
		locationField.setRows(1);
		locationField.setMold("select");
		locationField.setName("type");
		KeyNamePair[] locationKeyNamePair = getLocation();
		locationField.setRows(1);
		locationField.setMold("select");
		ZKUpdateUtil.setWidth(locationField, "100%");
		for (int i = 0; i < locationKeyNamePair.length; i++)
		{
			locationField.appendItem(locationKeyNamePair[i].getName(), locationKeyNamePair[i]);
		}
		locationField.setEnabled(true);
		locationField.addActionListener(this);
		row1.appendCellChild(locationField,2);
		
		//Assign to user
		//row1.appendCellChild(assigntoLabel,1);
		assigntoLabel.setStyle("font-weight:bold");
		//row1.appendCellChild(assigntoField.getComponent(),3);
		ZKUpdateUtil.setWidth(assigntoField.getComponent(),"100%");
		assigntoField.setValue(AD_UserTo_ID);
		MUser usertoassign=new MUser(Env.getCtx(),AD_UserTo_ID,null);
		assigntoField.setValue(usertoassign.getName());
		
		row1.appendCellChild(POcreatedlbl,1);
		POcreatedlbl.setStyle("font-weight:bold");
		
		POcreatedField.setRows(1);
		POcreatedField.setMold("select");
		POcreatedField.setName("Status");
		shiftPair = null ;
		list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "All"));//Own Vehicle"));
		list.add(new KeyNamePair(2, "PO Created"));
		list.add(new KeyNamePair(3, "Pending"));//Own Vehicle"));
		retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
        shiftPair=retValue;
		for (int i = 0; i < shiftPair.length; i++)
		{
			POcreatedField.appendItem(shiftPair[i].getName(), shiftPair[i]);
		}
		//POcreatedField.setSelectedIndex(2);
		row1.appendCellChild(POcreatedField,1);
		POcreatedField.addActionListener(this);
		POcreatedField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(POcreatedField, "100%");		// login user
		
		/*
		row1.appendCellChild(pocreated,1);
		pocreated.addEventListener(Events.ON_CLICK, this);
		pocreated.addActionListener(this);
		*/
		
		row1 = rows.newRow();		
		row1.setStyle("border-width:0.1px;background-color :#E6E6FA");
		
		PRLabel.setStyle("font-weight: bold");
		row1.appendCellChild(PRLabel,1);
		row1.appendCellChild(PRSearch.getComponent(),3);
		ZKUpdateUtil.setHflex(PRSearch.getComponent(), "true");
		
		prodLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(prodLabel,1);
		row1.appendCellChild(productSearch.getComponent(),4);
		ZKUpdateUtil.setHflex(productSearch.getComponent(), "true");
		
		row1.appendCellChild(activityLabel1,1);
		activityLabel1.setStyle("font-weight:bold"); 
		activityField1.setRows(1);
		activityField1.setMold("select"); 
		activityField1.setName("type"); 
		KeyNamePair[] aListKeyNamePair = getActivity(); 
		//activityField.setWidth("150px");
		ZKUpdateUtil.setWidth(activityField1, "100%");
		for (int i = 0; i < aListKeyNamePair.length; i++) {
			 
			activityField1.appendItem(aListKeyNamePair[i].getName(), aListKeyNamePair[i]); 
		} 
		activityField1.setEnabled(true);
		activityField1.addActionListener(this); 
		row1.appendCellChild(activityField1,2);
		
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
		if(((String)name).equals("AD_Org_ID"))
		{
			if(value =="" || value==null )
			{	
				AD_Org_ID=0;
			}
			else
			{			
				AD_Org_ID=Integer.parseInt((""+value));
			}
			getFilteredData();
		}
		else if(((String)name).equals("AD_User_ID"))
		{
			if(value =="" || value==null )
			{	
				AD_User_ID=0;
			}
			else
			{			
				AD_User_ID=Integer.parseInt((""+value));
			}
			getFilteredData();
		}
		else if(((String)name).equals("AD_UserTo_ID"))
		{
			AD_UserTo_ID=0;
			
			if(source == assigntoField) {
				if(value =="" || value==null )
				{	
					AD_UserTo_ID=0;
				}
				else
				{			
					AD_UserTo_ID=Integer.parseInt((""+value));
				}
				getFilteredData();
			}else {
				
			}
			
		}
		
		else if(((String)name).equals("M_Requisition_ID"))
		{
			M_Requisition_ID=0;
			if(value != null)
				M_Requisition_ID=Integer.parseInt((""+value));
			else
				M_Requisition_ID=0;
			getFilteredData();
			
		}
		else if(((String)name).equals("M_Product_ID"))
		{
			prod_ID=0;
			
			if(value != null)
				prod_ID=Integer.parseInt((""+value));
			else
				prod_ID=0;
			getFilteredData();
			
		}
	}

	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		if (source == locationField)
		{
			location_ID=0;
			ListItem listitemWareHouse = locationField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				location_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
			getFilteredData();
		}
		else if(source == activityField1) 
		{
			Segment_ID  = 0;
			ListItem listPeriod = activityField1.getSelectedItem();
			Object levelFieldValue =null;
			KeyNamePair levelFieldKeyNamePair = null;
			if (listPeriod != null)
			{				
				levelFieldKeyNamePair = (KeyNamePair)listPeriod.getValue();
				levelFieldValue= levelFieldKeyNamePair.getKey();
				Segment_ID =Integer.valueOf( levelFieldValue+"").intValue();
			}	
			getFilteredData();
		}
		else if (source == statusField)
		{
			status_ID=0;
			ListItem listitemWareHouse = statusField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				status_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
			getFilteredData();
		}
		
		else if (source == priorityField)
		{
			priority_ID=0;
			ListItem listitemWareHouse = priorityField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				priority_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
			getFilteredData();
		}
		/*
		else if(source == pocreated) {
			getFilteredData();
		}
		*/
		else if(source == POcreatedField) {
			po_statusNo=0;
			ListItem listitemWareHouse = POcreatedField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				po_statusNo=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
			getFilteredData();
		}
		else if (source == productSearch.getComponent()) {
			
			if(e.getName().equals(Events.ON_CHANGING)) {
				
				Lookup  lookup = productSearch.getLookup();
				InputEvent inputEvent = (InputEvent) e;
				String v = ((InputEvent)e).getValue();
				v = v.toLowerCase();
				if(inputEvent.getStart() > 0 ){
				{
				if (!Util.isEmpty(v)) {
					
					if (productSearch.getComponent().getItemCount() > 0)
						productSearch.getComponent().removeAllItems();
					
					productSearch.getComponent().appendItem( " " ,-1);
						
					 int size = lookup.getSize();
					 for (int i = 0; i < size; i++)
			            {
			                Object obj = lookup.getElementAt(i);
			                if (obj instanceof KeyNamePair)
			                {
			                	
			                    KeyNamePair lookupKNPair = (KeyNamePair) obj;
			                    boolean match = false;
			                	match = obj.toString().toLowerCase().contains(v);
			        			if(match) {
			        				productSearch.getComponent().appendItem(lookupKNPair.getName().length()==0 ? " " : lookupKNPair.getName(), lookupKNPair.getKey());
			                  
			        			}
			                }
			                else if (obj instanceof ValueNamePair)
			                {
			                    ValueNamePair lookupKNPair = (ValueNamePair) obj;
			                    boolean match = false;
			                	match = obj.toString().toLowerCase().contains(v);
			        			if(match) {
			        				productSearch.getComponent().appendItem(lookupKNPair.getName().length()==0 ? " " : lookupKNPair.getName(), lookupKNPair.getValue());			                    
			        			}
			            	}
			                else if (obj instanceof MLocator)
			                {
			                	MLocator lookupKNPair = (MLocator) obj;
			                	boolean match = false;
			                	match = obj.toString().toLowerCase().contains(v);
			        			if(match) {
			        				productSearch.getComponent().appendItem(lookupKNPair.getValue().length()==0 ? " " : lookupKNPair.getValue(), lookupKNPair.getM_Locator_ID());
			                    
			        			}
			            	}
			        	}
					 
					 
				}else {
					if (productSearch.getComponent().getItemCount() > 0)
						productSearch.getComponent().removeAllItems();
					
					productSearch.getComponent().appendItem( " " ,-1);
					
					int size = lookup.getSize();
					 for (int i = 0; i < size; i++)
			            {
			                Object obj = lookup.getElementAt(i);
			                if (obj instanceof KeyNamePair)
			                {
			                	
			                    KeyNamePair lookupKNPair = (KeyNamePair) obj;
			                    boolean match = false;
			                	productSearch.getComponent().appendItem(lookupKNPair.getName().length()==0 ? " " : lookupKNPair.getName(), lookupKNPair.getKey());
			                  
			                }
			                else if (obj instanceof ValueNamePair)
			                {
			                    ValueNamePair lookupKNPair = (ValueNamePair) obj;
			                    boolean match = false;
			                	productSearch.getComponent().appendItem(lookupKNPair.getName().length()==0 ? " " : lookupKNPair.getName(), lookupKNPair.getValue());			                    
			        			
			            	}
			                else if (obj instanceof MLocator)
			                {
			                	MLocator lookupKNPair = (MLocator) obj;
			                	boolean match = false;
			                	productSearch.getComponent().appendItem(lookupKNPair.getValue().length()==0 ? " " : lookupKNPair.getValue(), lookupKNPair.getM_Locator_ID());			                    
			            	}
			        	}
				}
				}
				}
				
				if(Util.isEmpty(v)) {

					if (productSearch.getComponent().getItemCount() > 0)
						productSearch.getComponent().removeAllItems();
					
					productSearch.getComponent().appendItem( " " ,-1);
					
					int size = lookup.getSize();
					 for (int i = 0; i < size; i++)
			            {
			                Object obj = lookup.getElementAt(i);
			                if (obj instanceof KeyNamePair)
			                {
			                	
			                    KeyNamePair lookupKNPair = (KeyNamePair) obj;
			                    boolean match = false;
			                	productSearch.getComponent().appendItem(lookupKNPair.getName().length()==0 ? " " : lookupKNPair.getName(), lookupKNPair.getKey());
			                  
			                }
			                else if (obj instanceof ValueNamePair)
			                {
			                    ValueNamePair lookupKNPair = (ValueNamePair) obj;
			                    boolean match = false;
			                	productSearch.getComponent().appendItem(lookupKNPair.getName().length()==0 ? " " : lookupKNPair.getName(), lookupKNPair.getValue());			                    
			        			
			            	}
			                else if (obj instanceof MLocator)
			                {
			                	MLocator lookupKNPair = (MLocator) obj;
			                	boolean match = false;
			                	productSearch.getComponent().appendItem(lookupKNPair.getValue().length()==0 ? " " : lookupKNPair.getValue(), lookupKNPair.getM_Locator_ID());			                    
			            	}
			        	}
				
				}				
			}						
		}

		else if (source == PRSearch.getComponent()) {
			
			if(e.getName().equals(Events.ON_CHANGING)) {
				
				Lookup  lookup = PRSearch.getLookup();
				InputEvent inputEvent = (InputEvent) e;
				String v = ((InputEvent)e).getValue();
				v = v.toLowerCase();
				if(inputEvent.getStart() > 0 ){
				{
				if (!Util.isEmpty(v)) {
					
					if (PRSearch.getComponent().getItemCount() > 0)
						PRSearch.getComponent().removeAllItems();
					
					PRSearch.getComponent().appendItem( " " ,-1);
						
					 int size = lookup.getSize();
					 for (int i = 0; i < size; i++)
			            {
			                Object obj = lookup.getElementAt(i);
			                if (obj instanceof KeyNamePair)
			                {
			                	
			                    KeyNamePair lookupKNPair = (KeyNamePair) obj;
			                    boolean match = false;
			                	match = obj.toString().toLowerCase().contains(v);
			        			if(match) {
			        				PRSearch.getComponent().appendItem(lookupKNPair.getName().length()==0 ? " " : lookupKNPair.getName(), lookupKNPair.getKey());
			                  
			        			}
			                }
			                else if (obj instanceof ValueNamePair)
			                {
			                    ValueNamePair lookupKNPair = (ValueNamePair) obj;
			                    boolean match = false;
			                	match = obj.toString().toLowerCase().contains(v);
			        			if(match) {
			        				PRSearch.getComponent().appendItem(lookupKNPair.getName().length()==0 ? " " : lookupKNPair.getName(), lookupKNPair.getValue());			                    
			        			}
			            	}
			                else if (obj instanceof MLocator)
			                {
			                	MLocator lookupKNPair = (MLocator) obj;
			                	boolean match = false;
			                	match = obj.toString().toLowerCase().contains(v);
			        			if(match) {
			        				PRSearch.getComponent().appendItem(lookupKNPair.getValue().length()==0 ? " " : lookupKNPair.getValue(), lookupKNPair.getM_Locator_ID());
			                    
			        			}
			            	}
			        	}
					 
					 
				}else {
					if (PRSearch.getComponent().getItemCount() > 0)
						PRSearch.getComponent().removeAllItems();
					
					PRSearch.getComponent().appendItem( " " ,-1);
					
					int size = lookup.getSize();
					 for (int i = 0; i < size; i++)
			            {
			                Object obj = lookup.getElementAt(i);
			                if (obj instanceof KeyNamePair)
			                {
			                	
			                    KeyNamePair lookupKNPair = (KeyNamePair) obj;
			                    boolean match = false;
			                	PRSearch.getComponent().appendItem(lookupKNPair.getName().length()==0 ? " " : lookupKNPair.getName(), lookupKNPair.getKey());
			                  
			                }
			                else if (obj instanceof ValueNamePair)
			                {
			                    ValueNamePair lookupKNPair = (ValueNamePair) obj;
			                    boolean match = false;
			                	PRSearch.getComponent().appendItem(lookupKNPair.getName().length()==0 ? " " : lookupKNPair.getName(), lookupKNPair.getValue());			                    
			        			
			            	}
			                else if (obj instanceof MLocator)
			                {
			                	MLocator lookupKNPair = (MLocator) obj;
			                	boolean match = false;
			                	PRSearch.getComponent().appendItem(lookupKNPair.getValue().length()==0 ? " " : lookupKNPair.getValue(), lookupKNPair.getM_Locator_ID());			                    
			            	}
			        	}
				}
				}
				}
				
				if(Util.isEmpty(v)) {

					if (PRSearch.getComponent().getItemCount() > 0)
						PRSearch.getComponent().removeAllItems();
					
					PRSearch.getComponent().appendItem( " " ,-1);
					
					int size = lookup.getSize();
					 for (int i = 0; i < size; i++)
			            {
			                Object obj = lookup.getElementAt(i);
			                if (obj instanceof KeyNamePair)
			                {
			                	
			                    KeyNamePair lookupKNPair = (KeyNamePair) obj;
			                    boolean match = false;
			                	PRSearch.getComponent().appendItem(lookupKNPair.getName().length()==0 ? " " : lookupKNPair.getName(), lookupKNPair.getKey());
			                  
			                }
			                else if (obj instanceof ValueNamePair)
			                {
			                    ValueNamePair lookupKNPair = (ValueNamePair) obj;
			                    boolean match = false;
			                	PRSearch.getComponent().appendItem(lookupKNPair.getName().length()==0 ? " " : lookupKNPair.getName(), lookupKNPair.getValue());			                    
			        			
			            	}
			                else if (obj instanceof MLocator)
			                {
			                	MLocator lookupKNPair = (MLocator) obj;
			                	boolean match = false;
			                	PRSearch.getComponent().appendItem(lookupKNPair.getValue().length()==0 ? " " : lookupKNPair.getValue(), lookupKNPair.getM_Locator_ID());			                    
			            	}
			        	}
				
				}				
			}						
		}
		
		else if(source == ldocNo){ 
			
			orderBy = "ldocNo";
			getFilteredData();
			
			if (ldocNo_asc == 0) 
				ldocNo_asc = 1;
			else
				ldocNo_asc = 0;
		}
		else if(source == lrcvDate){ 
			
			orderBy = "lrcvDate";
			getFilteredData();
			
			if (lrcvDate_asc == 0) 
				lrcvDate_asc = 1;
			else
				lrcvDate_asc = 0;
		}
		else if(source == lAssignDate){ 
			
			orderBy = "lAssignDate";
			getFilteredData();
			
			if (lAssignDate_asc == 0) 
				lAssignDate_asc = 1;
			else
				lAssignDate_asc = 0;
		}
		else if (source == docTypeField)
		{
			c_doctype_id=0;
			ListItem listitemWareHouse = docTypeField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				c_doctype_id=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
			getFilteredData();
			
		}
		else if (source == dateFrom) 
		{
			datefrom=dateFrom.getValue();
			getFilteredData();
		}
		else if (source == dateTo) 
		{
			if (dateTo.getValue() != null)
			{
				dateto=dateTo.getValue();
				getFilteredData();
			}
		}
		else if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			//enableOK();
		}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			//isCheck();
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}
		
		//=============by ayesha
		
		else if (source instanceof Label)
		{
			for (int i = 0; i < RequisitionLineListData.size(); i++) {
				
				ArrayList ln =(ArrayList) RequisitionLineListData.get(i);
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
			
			ArrayList ln=(ArrayList)RequisitionLineListData.get(loc);
			int M_Requisition_ID = (Integer) ln.get(0);
			MRequisition req = new MRequisition(Env.getCtx(), M_Requisition_ID, null);
			
			WAskPrintOption poView = new WAskPrintOption(m_WindowNo, M_Requisition_ID, null);
			poView.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {
			public void onEvent(Event event) throws Exception {							
			
			}
			});
			
			/*
			 * String msg =" Do you want to print Requisition "+req.getDocumentNo()+" ?";
			 * try { FDialog.ask(m_WindowNo, form,"",msg, new Callback<Boolean>() {
			 * 
			 * @Override public void onCallback(Boolean result) { if(result) {
			 * printReport(M_Requisition_ID, "Purchase Requisition"); } else{
			 * 
			 * } } }); } catch (Exception e1) {
			 * 
			 * }
			 */
		}
		else if(PRLineClsList.contains(source)) {
			
			int loc = PRLineClsList.indexOf(source);
			ArrayList ln=(ArrayList)RequisitionLineListData.get(loc);
			int M_RequisitionLine_ID = (Integer) ln.get(12);
			MRequisitionLine reqline= new MRequisitionLine(Env.getCtx(), M_RequisitionLine_ID, null);
			
			String msg =" Do you want to close selected Requisition Line "+reqline.getM_Product().getName()+" ?";
			try {
				FDialog.ask(m_WindowNo, form,"",msg, new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								reqline.setIsActive(false);
								if(!reqline.save()) {
									FDialog.error(m_WindowNo, form, "Error", "Requisition Line not closed.");
									return;
								}
								//getFilteredData() ;
								
								Checkbox cb = ( Checkbox) m_selectionList.get(loc);
								cb.setSelected(false);
								cb.setEnabled(false);	
								
								Button prprint = (Button) prPrintList.get(loc);
								prprint.setEnabled(false);
								
								WTableDirEditor assUser = (WTableDirEditor) reqLineAssignUserList.get(loc);
								assUser.setReadWrite(false);	
								//assUser.actionRefresh();
								
								Button clsprint = (Button) PRLineClsList.get(loc);
								clsprint.setEnabled(false);
								
								WDateEditor dateDlvField =(WDateEditor) reqLineDeliveryDateList.get(loc);
								dateDlvField.setReadWrite(false);	
							}
							else{
								
							}							
					}
				});
			} 
			catch (Exception e1) {
				
			}	
		}
		else if(poViewList.contains(source)) {
			
			int loc = poViewList.indexOf(source);
			ArrayList ln=(ArrayList)RequisitionLineListData.get(loc);
			int M_RequisitionLine_ID = (Integer) ln.get(12);
			MRequisitionLine reqline= new MRequisitionLine(Env.getCtx(), M_RequisitionLine_ID, null);
			

			if (M_RequisitionLine_ID > 0) {
				WPOInfoView poView = new WPOInfoView(m_WindowNo, M_RequisitionLine_ID, null);
				poView.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {
				public void onEvent(Event event) throws Exception {							
				}
			});
			}
		}
		//end
	}
	

	public void  addReqList()
	{
		
		if(m_selectionList.size() != 0)
		{
			m_selectionList.clear();
		}
		if(ReqListPanel !=null)
		{
			ReqListPanel.getChildren().clear();
		}
		if(productRow != null)
		{
			productRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}	
		
		//==========
		if (productColRow1 != null) {
			productColRow1.getChildren().clear();
		}
		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}
		//end
		
		daterequiredList.clear();
		//=================
		reqLabelList.clear();
		prPrintList.clear();
		reqLineAssignUserList.clear();
		reqLineDeliveryDateList.clear();
		poPrintList.clear();
		reqLineReAssignUserList.clear();
		PRLineClsList.clear();
		poViewList.clear();
		//=================
		
		productColRow1 = productRows1.newRow();
		productColRow1.setStyle("border-width:0.1px;background-color :#ADD8E6");

		//LeaveColRow = productRows.newRow();
		//LeaveColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t=new Label("Select");
		t.setStyle("font-weight:bold");
		productColRow1.appendCellChild(t,1);

		t=new Label("SL No.");
		t.setStyle("font-weight:bold");
		productColRow1.appendCellChild(t,1);
		
		t=new Label("PR Print");
		t.setStyle("font-weight:bold");
		productColRow1.appendCellChild(t,2);
		
		/*
		t=new Label("Requisition Date");
		t.setStyle("font-weight:bold");
		productColRow1.appendCellChild(t,2);
		
		t=new Label("Requisition No");
		t.setStyle("font-weight:bold");
		productColRow1.appendCellChild(t,4);
		*/
		
		lrcvDate =new Label("Requisition Date");
		lrcvDate.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		lrcvDate.addEventListener(Events.ON_CLICK, this);
		productColRow1.appendCellChild(lrcvDate,2);
				
		ldocNo=new Label("Requisition No");
		ldocNo.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		ldocNo.addEventListener(Events.ON_CLICK, this);
		productColRow1.appendCellChild(ldocNo,4);
		//t.setStyle("font-weight:bold;text-align:center");
		//productColRow1.appendCellChild(t,3);
		
		
		t=new Label("Item Name");
		t.setStyle("font-weight:bold");
		productColRow1.appendCellChild(t,3);
		
		t=new Label("Qty");
		t.setStyle("font-weight:bold");
		productColRow1.appendCellChild(t,2);
		
		t=new Label("Organization");
		t.setStyle("font-weight:bold");
		productColRow1.appendCellChild(t,3);
		
		t=new Label("Date Required");
		t.setStyle("font-weight:bold");
		productColRow1.appendCellChild(t,2);
				
		t=new Label("User");
		t.setStyle("font-weight:bold");
		productColRow1.appendCellChild(t,2);
		
		t=new Label("Status");
		t.setStyle("font-weight:bold");
		productColRow1.appendCellChild(t,2);
						
		t=new Label("SCM Assigned");
		t.setStyle("font-weight:bold");
		//productColRow1.appendCellChild(t,3);
				
		t=new Label("Delivery Date");
		t.setStyle("font-weight:bold");
		//productColRow1.appendCellChild(t,3);
		
		lAssignDate.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		lAssignDate.addEventListener(Events.ON_CLICK, this);
		productColRow1.appendCellChild(lAssignDate,3);
				
		t=new Label("Priority");
		t.setStyle("font-weight:bold");
		productColRow1.appendCellChild(t,2);
		
		t=new Label("PO No");
		t.setStyle("font-weight:bold");
		//productColRow1.appendCellChild(t,2);
		
		t=new Label("PO Amount");
		t.setStyle("font-weight:bold");
		//productColRow1.appendCellChild(t,2);
		
		t=new Label("PO Print");
		t.setStyle("font-weight:bold");
		//productColRow1.appendCellChild(t,2);
		
		t=new Label("Re-Assignment");
		t.setStyle("font-weight:bold");
		//productColRow1.appendCellChild(t,3);
		
		t=new Label("Close");
		t.setStyle("font-weight:bold");
	//	productColRow1.appendCellChild(t,2);
		
		t=new Label("PO No");
		t.setStyle("font-weight:bold;text-align:center");
		productColRow1.appendCellChild(t,2);
		
		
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
	
	private void display_Line(ArrayList line, int ln)
	{
		DecimalFormat df = new DecimalFormat("#,###.00");
		productRow = productRows.newRow();  
		if(ln%2==0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");
		
	   int M_Requisition_ID = (Integer) line.get(0);
	   String orgname=(String) line.get(1);
	   String doctypename=(String) line.get(2);
	   String loginuser=(String) line.get(3);
	   String requisitionno=(String) line.get(4);
	   String datedoc=(String) line.get(5);
	   String daterequired=(String) line.get(6);
	   String priority=(String) line.get(7);
	   String location=(String) line.get(8);
	   BigDecimal amount = (BigDecimal) line.get(9);
	   String docstatus=(String) line.get(10);
	   String status=(String) line.get(11);
	   int M_RequisitionLine_ID = (Integer) line.get(12);
	   
	   	Checkbox cb = new Checkbox();
		cb.setEnabled(true);
		cb.addActionListener(this);		
		cb.setSelected(false);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb,1);
		
		productRow.appendCellChild(new Label(""+ln),1);	
		
		MRequisitionExt req= new MRequisitionExt(Env.getCtx(), M_Requisition_ID, null);
		MRequisitionLine reqline= new MRequisitionLine(Env.getCtx(), M_RequisitionLine_ID, null);
		
		Button addBtn1 = new Button("Print");
        String tooltiptext="Print PR Report .";
		addBtn1.setTooltiptext(tooltiptext);
		addBtn1.addEventListener(Events.ON_CLICK, this);
		addBtn1.setStyle("height: 20px; width:70px; left:01px; color: red;font-weight:bold");
		addBtn1.setEnabled(true);
		productRow.appendCellChild(addBtn1,2);
		ZKUpdateUtil.setWidth(addBtn1, "100%");
		prPrintList.add(addBtn1);
		
		productRow.appendCellChild(new Label(""+datedoc),2);

		Label t = new Label(requisitionno);
		t.setStyle("font-weight: bold");
		productRow.appendCellChild(t,4);
		//===========by ayesha
		t.addEventListener(Events.ON_CLICK, this);
		t.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color: blue");
		reqLabelList.add(t);
		//end
		
		if(reqline.getM_Product().getName() != null )
			t = new Label(reqline.getM_Product().getName());
		else
			t = new Label("");
		productRow.appendCellChild(t,3);
		
		t = new Label(""+reqline.getQty().setScale(2, BigDecimal.ROUND_FLOOR));
		productRow.appendCellChild(t,2);
		
		productRow.appendCellChild(new Label(orgname),3);
		
		productRow.appendCellChild(new Label(""+daterequired),2);

		if( req.getAD_User().getC_BPartner().getName() != null)
			loginuser = req.getAD_User().getC_BPartner().getName();				
		productRow.appendCellChild(new Label(loginuser),2);
		
		t = new Label(status);
		if(status.equals("Assigned")) {
			//cb.setEnabled(false);
			t.setStyle("font-weight: bold; color: green");
		}else {
			t.setStyle("font-weight: bold; color: red");
		}				
		productRow.appendCellChild(t,2);//docstatus	
		
		WTableDirEditor assigntoField = new WTableDirEditor ("AD_UserTo_ID", false, false, true, assigneduserL);
		//assigntoField.actionRefresh();
		if(req.getAD_UserTo_ID() > 0) {
			MUser usr = new MUser(Env.getCtx(), req.getAD_UserTo_ID() , null);
			if(usr.getC_BPartner().getName() != null)
				t= new Label(""+usr.getC_BPartner().getName());
			else
				t= new Label(""+usr.getName());
			//productRow.appendCellChild(t,3);//assigned to
			assigntoField.setValue(usr.get_ID());
		}else {
			assigntoField.addValueChangeListener(this);
			
			//productRow.appendCellChild(assigntoField.getComponent(),3);
			ZKUpdateUtil.setWidth(assigntoField.getComponent(), "100%");

		}
		assigntoField.setReadWrite(false);		
		reqLineAssignUserList.add(assigntoField);
		
		WDateEditor dateDlvField =new WDateEditor("dateDlvField", true, false, true,null);
		productRow.appendCellChild(dateDlvField.getComponent(),3);
		/*
		if(reqline.getDeliveryDate() != null)
			dateDlvField.setValue(reqline.getDeliveryDate());
			*/
		if(req.getAssignDate() != null)
			dateDlvField.setValue(req.getAssignDate());
		
		reqLineDeliveryDateList.add(dateDlvField);
		
		productRow.appendCellChild(new Label(priority),2);
				
		//productRow.appendCellChild(new Label(""),2);
		//productRow.appendCellChild(new Label(""),2);
		
		addBtn1 = new Button("Print");
        tooltiptext="Print PO Report .";
		addBtn1.setTooltiptext(tooltiptext);
		addBtn1.addEventListener(Events.ON_CLICK, this);
		addBtn1.setStyle("height: 20px; width:70px; left:01px; color: red;font-weight:bold");
		addBtn1.setEnabled(false);
		//productRow.appendCellChild(addBtn1,2);
		ZKUpdateUtil.setWidth(addBtn1, "100%");
		poPrintList.add(addBtn1);
		
		WTableDirEditor rassigntoField = new WTableDirEditor ("AD_UserTo_ID", false, false, true, assigneduserL);
		rassigntoField.addValueChangeListener(this);
		//rassigntoField.actionRefresh();
		//productRow.appendCellChild(rassigntoField.getComponent(),3);
		reqLineReAssignUserList.add(rassigntoField);
		ZKUpdateUtil.setWidth(rassigntoField.getComponent(), "100%");
		rassigntoField.setReadWrite(false);	
		
		addBtn1 = new Button("Close");
		addBtn1.setTooltiptext(tooltiptext);
		addBtn1.addEventListener(Events.ON_CLICK, this);
		addBtn1.setStyle("height: 20px; width:70px; left:01px; color: red;font-weight:bold");
		addBtn1.setEnabled(false);
		//productRow.appendCellChild(addBtn1,2);
		ZKUpdateUtil.setWidth(addBtn1, "100%");
		PRLineClsList.add(addBtn1);
		
		addBtn1 = new Button("View");
		tooltiptext="View PO Info .";
		addBtn1.setTooltiptext(tooltiptext);
		addBtn1.addEventListener(Events.ON_CLICK, this);
		//addBtn1.setStyle("height: 20px; width:70px; left:01px; color: red;font-weight:bold");
		addBtn1.setEnabled(false);
		productRow.appendCellChild(addBtn1,2);
		ZKUpdateUtil.setWidth(addBtn1, "100%");
		poViewList.add(addBtn1);
		boolean isokay = isPORemaingOfReq(M_RequisitionLine_ID); 
		if(isokay) {
			addBtn1.setEnabled(true);
		}else {
			addBtn1.setEnabled(false);
		}
		//if(!reqline.isActive()) {
			cb.setSelected(false);
			cb.setEnabled(false);
			dateDlvField.setReadWrite(false);
		//}
		
	}

	/**
	 * 	Get Array of getDocType
	 *	@return DocType
	 */
	private KeyNamePair[] getDocType()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = ""
			+"SELECT C_Doctype_ID,name  FROM  C_Doctype  " +
					" WHERE  isActive='Y' "
					+ " and docbasetype='POR' "
					+ " and name not in('Bill Checking') "
					+ " and AD_Client_ID="+AD_Client_ID
					+" ORDER BY name";	//17 June 09
					
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "C_Doctype", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getDocType

	/**
	 * 	Get Array of getDocType
	 *	@return DocType
	 */
	private KeyNamePair[] getPriorityList()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = "SELECT value,name FROM AD_Ref_List WHERE AD_Reference_ID=154 and isActive='Y'";	
					
		return DB.getKeyNamePairs(sql, true);
		
	}	//	getDocType
	
	private KeyNamePair[] getLocation()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		boolean isaccess = false;
		String sql1 = "select User2_ID from T_Location where "
				+ "isactive ='Y' and ad_user_id="+AD_User_ID
				+ " and ad_org_ID = "+AD_Org_ID
				;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		try
		{
			pstmt1 = DB.prepareStatement(sql1, null);
			rs1 = pstmt1.executeQuery();
			if (rs1.next())
			{
				isaccess=true;
			}
			rs1.close();
			pstmt1.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, "getWarehouses", ex);
		}
		finally
		{
			DB.close(rs1, pstmt1);
			rs1 = null; pstmt1 = null;
		}
		
		String extq="";
		if(isaccess) {
			
			extq=" and C_ElementValue_ID in( select User2_ID  "
					+ "      from  T_Location where  isactive ='Y' "
					+ "and AD_User_ID =    "+AD_User_ID +""
							+ " and ad_org_ID = "+AD_Org_ID+" ) ";
		}
		
		
		String sql = "Select C_ElementValue_ID,name from C_ElementValue \n" + //value||'-'||
				"where C_ElementValue.IsActive='Y' AND C_ElementValue.IsSummary='N' \n" + 
				"AND C_ElementValue.C_Element_ID IN (SELECT C_Element_ID FROM C_AcctSchema_Element ase "
				+ " WHERE ase.ElementType='U2' AND ase.AD_Client_ID="+AD_Client_ID+") "
						+ extq;	
					
		return DB.getKeyNamePairs(sql, true);
		
	}	//	getDocType
	
	


	
	private void isCheck()
	{
		if(AD_UserTo_ID <= 0){
			//FDialog.error(m_WindowNo, form, "Error", "Please Select Assign To.");
			//return;
		}
	/*	if(c_doctype_id <= 0){
			FDialog.error(m_WindowNo, form, "Error", "Please Select Requisition Type.");
			return;
		}
		if(dateDocField.getValue() == null){
			FDialog.error(m_WindowNo, form, "Error", "Please Select Document Date.");
			return;
		}
		if(dateRequiredField.getValue() == null){
			FDialog.error(m_WindowNo, form, "Error", "Please Select Required Date.");
			return;
		}
		if(priority_ID <= 0)
		{
			FDialog.error(m_WindowNo, form, "Error", "Please Select Priority.");
			return;
		}
		*/
		///if(m_reqProdList != null && m_reqProdList.size() > 0){
		if(RequisitionLineListData != null && RequisitionLineListData.size() > 0){
			
		}
		else{
			FDialog.error(m_WindowNo, form, "Error", "No Data found.");
			return;
		}
		
		boolean isselected = false;
		for (int i = 0; i < m_selectionList.size(); i++) 
  		{
			if (isSelectionSelected(m_selectionList.get(i))) {
				isselected= true;
				
				ArrayList ln=(ArrayList)RequisitionLineListData.get(i);
				int M_RequisitionLine_ID = (Integer) ln.get(12);
				MRequisitionLine reqline = new MRequisitionLine(Env.getCtx(),M_RequisitionLine_ID, null );
				MRequisitionExt req= new MRequisitionExt(Env.getCtx(), reqline.getM_Requisition_ID(), null);
				
				WTableDirEditor assUser = (WTableDirEditor) reqLineAssignUserList.get(i);
				int assignedto_ID = 0;
				if(assUser.getValue() != null)
					assignedto_ID = (Integer)assUser.getValue();
				
				if(assignedto_ID <= 0){
					FDialog.error(m_WindowNo, form, "Error", "Please Select Assign To"
							+ " for Requisition Line ["+reqline.getM_Requisition().getDocumentNo()+
							", "+reqline.getM_Product().getName()+"] "
							+ ".");
					return;
				}else {
					
					if(req.getAD_UserTo_ID() > 0) {
						WTableDirEditor assUser2 = (WTableDirEditor) reqLineReAssignUserList.get(i);
						assignedto_ID=0;
						if(assUser2.getValue() != null)
							assignedto_ID = (Integer)assUser2.getValue();
						
						if(assignedto_ID <= 0){
							FDialog.error(m_WindowNo, form, "Error", "Please Select Assign To"
									+ " for Requisition Line ["+reqline.getM_Requisition().getDocumentNo()+
									", "+reqline.getM_Product().getName()+"] "
									+ ".");
							return;
						}
					}
				}
				
				if(assignedto_ID > 0) {
					boolean isokay = isPORemaingOfReq(M_RequisitionLine_ID);  
					if(!isokay) {
						FDialog.error(m_WindowNo, form, "Error", "PO already created "
								+ " for Requisition Line ["+reqline.getM_Requisition().getDocumentNo()+
								", "+reqline.getM_Product().getName()+"] "
								+ ".");
						return;
					}
				}				
				//break;
			}			
  		}
		
		if(!isselected) {
			FDialog.error(m_WindowNo, form, "Error", "No Record Selected.");
			return;
		}
		
		
		try {
			FDialog.ask(m_WindowNo, form,"Want To Assign","", new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{
							cmd_save();
						}
						else{
						}
				}
			});
		} 
		catch (Exception e) {
		}
	}

	private boolean isPORemaingOfReq(int m_RequisitionLine_ID) {
		boolean isokay = false;
		
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select m_requisitionline_ID from m_requisitionline where m_requisitionline_ID in "
				+" (Select distinct   m_requisitionline_ID "+
				"From " + 
				"( " + 
				"SELECT   ln.m_requisition_ID as Requision_ID, documentno " + 
				"    ,ln.m_requisitionline_ID " + 
				"from     M_Requisition rq " + 
				"    Join M_RequisitionLine  ln on (rq.M_Requisition_ID=ln.M_Requisition_ID) " + 
				"    left join c_orderline oln  on(ln.c_orderline_id = oln.c_orderline_id) " + 
				"    left join c_orderline orln  on(ln.M_RequisitionLine_id = orln.M_RequisitionLine_id) " + 
				"where     rq.AD_Client_ID="+AD_Client_ID+""
						//+ " and rq.AD_Org_ID =  "+AD_Org_ID
						+ "  and rq.docstatus in ('CO','CL') "
						+ " and ln.m_RequisitionLine_ID = "+m_RequisitionLine_ID+
				" Group by ln.m_requisition_ID, documentno,ln.m_requisitionline_ID " + 
				"Having  coalesce(sum(coalesce(oln.qtyordered,0)+coalesce(orln.qtyordered,0)),0) > 0 "
				+ ""+
				")pp ) ";
				
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				isokay = true;
					
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}	
		return isokay;
	}


	private void cmd_save() {
		Boolean IsCommit = true;
		info="";
		record_ID=0;
		String reqNo="";
		///Timestamp DateDoc=(Timestamp)dateDocField.getValue();
		///Timestamp DateReq=(Timestamp)dateRequiredField.getValue();
		try
		{
			trx = Trx.get(Trx.createTrxName("WRequisitionAssignForm"), true);
			System.out.println("WRequisitionAssignmentForm.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	if(trx.isActive())
			{
	      		if(m_selectionList != null && m_selectionList.size() > 0){
	      			
	      		for (int i = 0; i < m_selectionList.size(); i++) 
	      		{
					if (!isSelectionSelected(m_selectionList.get(i))) {
						continue;
					}	
					ArrayList ln =(ArrayList) RequisitionLineListData.get(i);
					int M_Requisition_ID = (Integer) ln.get(0);
				//	int M_Requisition_ID = (Integer) ln.get(0);
				//	MRequisition r = new MRequisition(Env.getCtx(),M_Requisition_ID,null);
					//r.setAD_UserTo_ID(AD_UserTo_ID);
					int M_RequisitionLine_ID = (Integer) ln.get(12);
					MRequisitionLineExt reqline = new MRequisitionLineExt(Env.getCtx(),M_RequisitionLine_ID, trx.getTrxName() );
					MRequisitionExt req= new MRequisitionExt(Env.getCtx(), reqline.getM_Requisition_ID(), null);
					
					int assignedto_ID = 0;
					if(req.getAD_UserTo_ID() > 0) {
						
						WTableDirEditor assUser2 = (WTableDirEditor) reqLineReAssignUserList.get(i);
						assignedto_ID=0;
						if(assUser2.getValue() != null)
							assignedto_ID = (Integer)assUser2.getValue();
						
						req.setAD_UserTo_ID(assignedto_ID);
						
					}else {
						
						WTableDirEditor assUser = (WTableDirEditor) reqLineAssignUserList.get(i);
						if(assUser.getValue() != null)
							assignedto_ID = (Integer)assUser.getValue();
						
						req.setAD_UserTo_ID(assignedto_ID);
					}
					
					WDateEditor dateDlvField =(WDateEditor) reqLineDeliveryDateList.get(i);
					Timestamp dateDlv = (Timestamp)dateDlvField.getValue();
					reqline.setDeliveryDate(dateDlv);
					
					
					boolean rqSave=reqline.save();
  					
  					if(!rqSave){
  						info=info+" Requisition Line Not Saved.";
  						IsCommit = false;
  					}
  					else{
  						//reqNo=r.getDocumentNo();
  					}
 	      		}
		      	if (IsCommit == true)
				{
					trx.commit();
					getFilteredData();
					info = "Assigned Successfully. " ;//Requisition No : "+reqNo;
					info=info+"<br>"
							+ "<font color=blue face=verdana>Make sure your printer is ready."
							+ "</font><br><font size=2 face=verdana></n>";
				}
				else
				{
					System.out.println(":========Transaction rollbacking start=============");
					try{
						trx.rollback();
						info = info+ " Transaction Rolled Back.Could not save.";
						FDialog.error(m_WindowNo, form, "Message", info);
					}
					catch (Exception e1) {
						System.out.println("trx Rollback Excep"+ e1.getMessage());
					}
				}
			}
			}
		}
		catch(Exception e)
		{
			e.printStackTrace();
			try{
				trx.rollback();
				info = info+" Transaction Rolled Back.Could not save.";
				FDialog.error(m_WindowNo, form, "Message", info);
			}
			catch (Exception e1) {
				System.out.println("trx Rollback Excep"+ e1.getMessage());
			}
			System.out.println("trx Rollback Excep"+ e.getMessage());
		}
		finally
		{
			if(trx != null)
		    {
	        	trx.close();
	     		trx = null;
		    }
		}
	}
	
	private void cmd_selection(Object source) {
		for (int i = 0; i < m_selectionList.size(); i++)
		{ 
			if (source == m_selectionList.get(i))
			{
				boolean selected = isSelectionSelected(source);
				System.out.println(selected);
				
				Button prprint = (Button) prPrintList.get(i);
				prprint.setEnabled(selected);
				
				WTableDirEditor assUser = (WTableDirEditor) reqLineAssignUserList.get(i);
				assUser.setReadWrite(selected);	
				assUser.actionRefresh();
				
				Button clsprint = (Button) PRLineClsList.get(i);
				clsprint.setEnabled(selected);
				
				ArrayList ln=(ArrayList)RequisitionLineListData.get(i);
				int M_RequisitionLine_ID = (Integer) ln.get(12);
				MRequisitionLine reqline= new MRequisitionLine(Env.getCtx(), M_RequisitionLine_ID, null);
				MRequisitionExt req= new MRequisitionExt(Env.getCtx(), reqline.getM_Requisition_ID(), null);
				
				WTableDirEditor assUser2 = (WTableDirEditor) reqLineReAssignUserList.get(i);
				
				
				if(assUser.getValue() != null ) {
					int assignedUsr_ID = req.getAD_UserTo_ID();
					if(assignedUsr_ID > 0) {
						assUser.setValue(assignedUsr_ID);
						assUser2.setReadWrite(selected);
						assUser2.actionRefresh();
					}else {
						assUser2.setReadWrite(false);
					}					
				}
				
				WDateEditor dateDlvField =(WDateEditor) reqLineDeliveryDateList.get(i);
				dateDlvField.setReadWrite(selected);			
			}
		}
	}
	
	private void clearAll(){
			addReqList();
			///locationField.setValue(null);
		///	location_ID=0;
			//priorityField.setValue(null);
		//	priority_ID=0;

			
	}
	
	/**
	 * 	Is Selection Selected
	 *	@param source CheckBox or RadioButton
	 *	@return true if selected
	 */
	
	private boolean isSelectionSelected (Object source)
	{
		boolean retValue = false;
		
		if (source instanceof Checkbox)
			retValue = ((Checkbox)source).isChecked();
		else if (source instanceof Radio)
			retValue = ((Radio)source).isChecked();
		else
			log.log(Level.SEVERE, "Not valid - " + source);
		
		return retValue;
	}	//	isSelected
	

	
	private void getRequisitionLineData() 
	{
		
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		
		String org_ext="";
		//String doctype_ext="";
		String priority_ext="";
		String location_ext="";
		String loginuser_ext="";
		String daterange_ext="";
		String status_ext="";
		String Ustatus_ext="";
		
		String po_ext="";
		
		String prod_ext="";
		String req_ext="";
		
		String fdate=null,tdate=null;
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		if(datefrom!=null)
		{
			fdate = dateFormat.format(datefrom);
		}
		if(dateto!=null)
		{
			tdate = dateFormat.format(dateto);
		}
	       
		if(AD_Org_ID>0) org_ext=" and req.ad_org_id="+AD_Org_ID+"";
		if(priority_ID>0) priority_ext=" and priorityrule='"+priority_ID+"'";
		//if(c_doctype_id>0) doctype_ext=" and c_doctype_id="+c_doctype_id+"";
		if(location_ID>0) location_ext=" and user2_id="+location_ID+"";
		if(AD_User_ID>0) loginuser_ext=" and ad_user_id="+AD_User_ID+"";
		if(datefrom!=null && dateto!=null) daterange_ext=" and (datedoc between '"+fdate+"' and '"+tdate+"')";
		if(status_ID ==1) {
			status_ext=" and coalesce(reqLine.ad_userto_id,0) > 0 ";
		}
		if(status_ID ==2) {
			status_ext=" and (coalesce(reqLine.ad_userto_id,0) <= 0 or coalesce(reqLine.ad_userto_id,0)  is null) "
					+ " and req.m_requisition_id in "
					+" (Select distinct   Requision_ID "+
					"From " + 
					"( " + 
					"SELECT   ln.m_requisition_ID as Requision_ID, documentno " + 
					"    ,ln.m_requisitionline_ID " + 
					"from     M_Requisition rq " + 
					"    Join M_RequisitionLine  ln on (rq.M_Requisition_ID=ln.M_Requisition_ID) " + 
					"    left join c_orderline oln  on(ln.c_orderline_id = oln.c_orderline_id) " + 
					"    left join c_orderline orln  on(ln.M_RequisitionLine_id = orln.M_RequisitionLine_id) " + 
					"where     rq.AD_Client_ID="+AD_Client_ID+""
							//+ " and rq.AD_Org_ID =  "+AD_Org_ID
							+ "  and rq.docstatus in ('CO','CL') "+
					"Group by ln.m_requisition_ID, documentno,ln.m_requisitionline_ID " + 
					"Having (ln.qty) > coalesce(sum(coalesce(oln.qtyordered,0)+coalesce(orln.qtyordered,0)),0)  "
					+ ""+
					")pp ) "
					+ "";
		}
		//if(status_ID ==0) {
			status_ext=" and (coalesce(reqLine.ad_userto_id,0) <= 0 or coalesce(reqLine.ad_userto_id,0)  is null) "
				/*	+ " and req.m_requisition_id in "
					+" (Select distinct   Requision_ID "+
					"From " + 
					"( " + 
					"SELECT   ln.m_requisition_ID as Requision_ID, documentno " + 
					"    ,ln.m_requisitionline_ID " + 
					"from     M_Requisition rq " + 
					"    Join M_RequisitionLine  ln on (rq.M_Requisition_ID=ln.M_Requisition_ID) " + 
					"    left join c_orderline oln  on(ln.c_orderline_id = oln.c_orderline_id) " + 
					"    left join c_orderline orln  on(ln.M_RequisitionLine_id = orln.M_RequisitionLine_id) " + 
					"where     rq.AD_Client_ID="+AD_Client_ID+""
							//+ " and rq.AD_Org_ID =  "+AD_Org_ID
							+ "  and rq.docstatus in ('CO','CL') "+
					"Group by ln.m_requisition_ID, documentno,ln.m_requisitionline_ID " + 
					"Having (ln.qty) > coalesce(sum(coalesce(oln.qtyordered,0)+coalesce(orln.qtyordered,0)),0)  "
					+ ""+
					")pp ) "
					*/
					+ "";

		//}
		if(AD_UserTo_ID > 0) {
			Ustatus_ext= " and coalesce(reqLine.ad_userto_id,0)  = "+AD_UserTo_ID+" ";
		}
		
		if(M_Requisition_ID > 0) {
			req_ext=" and req.M_Requisition_ID = "+M_Requisition_ID;
		}
		if(prod_ID > 0) {
			prod_ext=" and reqLine.M_Product_ID = "+prod_ID;
		}
		
		String segment_ext="";
		if(Segment_ID > 0) {
			segment_ext = " and reqLine.C_Activity_ID = "+Segment_ID;
		}
		
		String sqlOrderBy=" ";
		
		if(orderBy != null && orderBy.equals("ldocNo")){ 
			sqlOrderBy = " req.Documentno asc ";
			if (ldocNo_asc == 1) 	sqlOrderBy = " req.Documentno desc";
		}
		else if(orderBy != null &&  orderBy.equals("lrcvDate")){ 
			sqlOrderBy = " req.DateDoc asc ";
			if (lrcvDate_asc == 1) 	sqlOrderBy = " req.DateDoc desc";
		}
		else if( orderBy != null &&  orderBy.equals("lAssignDate")) {
			sqlOrderBy = " reqLine.assignDate  asc ";
			if (lAssignDate_asc == 1) 	sqlOrderBy = " reqLine.assignDate desc";
		}			
		else
			sqlOrderBy = " req.DateDoc desc";
		
		
		//if(pocreated.isSelected()) {
		if(  po_statusNo == 1) {
			po_ext =  "";
		}
			
		if(  po_statusNo == 2) {
			
			po_ext =  " and reqLine.M_RequisitionLine_ID in "
					+" (Select distinct   M_RequisitionLine_ID "+
					"From " + 
					"( " + 
					"SELECT   ln.m_requisition_ID as Requision_ID, documentno " + 
					"    ,ln.m_requisitionline_ID " + 
					"from     M_Requisition rq " + 
					"    Join M_RequisitionLine  ln on (rq.M_Requisition_ID=ln.M_Requisition_ID) " + 
					"    left join c_orderline oln  on(ln.c_orderline_id = oln.c_orderline_id) " + 
					"    left join c_orderline orln  on(ln.M_RequisitionLine_id = orln.M_RequisitionLine_id) " + 
					"where     rq.AD_Client_ID="+AD_Client_ID+""
							//+ " and rq.AD_Org_ID =  "+AD_Org_ID
							+ "  and rq.docstatus in ('CO','CL') "+
					"Group by ln.m_requisition_ID, documentno,ln.m_requisitionline_ID " + 
					" having coalesce(sum(coalesce(oln.qtyordered,0)+coalesce(orln.qtyordered,0)),0) >0 "
					+ ""+
					")pp ) "
					+ "";
		}
		if(  po_statusNo == 3) {
			
			po_ext =  " and reqLine.M_RequisitionLine_ID not in "
					+" (Select distinct   M_RequisitionLine_ID "+
					"From " + 
					"( " + 
					"SELECT   ln.m_requisition_ID as Requision_ID, documentno " + 
					"    ,ln.m_requisitionline_ID " + 
					"from     M_Requisition rq " + 
					"    Join M_RequisitionLine  ln on (rq.M_Requisition_ID=ln.M_Requisition_ID) " + 
					"    left join c_orderline oln  on(ln.c_orderline_id = oln.c_orderline_id) " + 
					"    left join c_orderline orln  on(ln.M_RequisitionLine_id = orln.M_RequisitionLine_id) " + 
					"where     rq.AD_Client_ID="+AD_Client_ID+""
							//+ " and rq.AD_Org_ID =  "+AD_Org_ID
							+ "  and rq.docstatus in ('CO','CL') "+
					"Group by ln.m_requisition_ID, documentno,ln.m_requisitionline_ID " + 
					" having coalesce(sum(coalesce(oln.qtyordered,0)+coalesce(orln.qtyordered,0)),0) >0 "
					+ ""+
					")pp ) "
					+ "";
		}
				
		String sql=" SELECT req.m_requisition_id, \n"
				+ "(select name from ad_org where ad_org_id=req.ad_org_id) as orgname,\n"
				+ "(select name from c_doctype where c_doctype_id=req.c_doctype_id) as doctype,\n"
				+ "(select name from ad_user where ad_user_id=req.ad_user_id) as loginuser,\n"
				+ "(select name from AD_Ref_List where AD_Reference_ID=154 and value=priorityrule) as priority,\n"
				+ "(select name from C_ElementValue where C_ElementValue_id=req.user2_id) as location\n"
				+ ", case when coalesce(reqLine.ad_userto_id,0) > 0 then 'Assigned' else 'Not Assigned' end"
				+ " ,reqLine.M_RequisitionLine_ID "
				//+ "from M_Requisition req where coalesce(ad_userto_id,0)=0 and req.AD_Client_ID="+Env.getAD_Client_ID(Env.getCtx())+" and isActive ='Y' and docstatus in('CO')\n"
				+ " from M_Requisition req "
				+ " join M_RequisitionLine reqLine on(reqLine.M_Requisition_ID = req.M_Requisition_ID)  "
				+ " where  req.AD_Client_ID="+Env.getAD_Client_ID(Env.getCtx())
			//	+" and reqLine.isActive ='Y' "
				+ " and docstatus in('CO')\n"
				+ " and reqLine.M_Product_ID > 0 "
				+ " and reqLine.AD_UserTo_ID = "+login_AD_User_ID //coalesce(ad_userto_id,0)=0
				+ ""+org_ext+" "+priority_ext+" "+location_ext+" "+loginuser_ext+"  "+daterange_ext+" "
				//+status_ext
				+" "+Ustatus_ext+" "+" "+po_ext+" "+req_ext+" "+prod_ext+" "+segment_ext
				;
			
	
		sql =sql+ " order by "+sqlOrderBy ;
		
		int cnt =0;

		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
					//Vector v= new Vector();
					int requisition_id=rs.getInt(1);
					String orgname=rs.getString(2);
					String doctypename=rs.getString(3);
					String loginuser=rs.getString(4);
					String priority=rs.getString(5);
					String location=rs.getString(6);
					String assignment = rs.getString(7);
					
					int requisitionline_id=rs.getInt(8);
					
					MRequisition req= new MRequisition(Env.getCtx(), requisition_id, null);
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
					line.add(requisitionline_id); // 12
					
					RequisitionLineListData.add(line);
										
					cnt++;
						
					if(cnt >= 200)
						break;
									
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}	
	}
	private void getFilteredData() 
	{
		RequisitionLineListData.clear();
		getRequisitionLineData();
		clearAll();
		for(int i= 0; i<RequisitionLineListData.size();i++) {
			ArrayList ln=(ArrayList)RequisitionLineListData.get(i);
			display_Line(ln, i+1);
		}
	}
	
	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;
	String trxName=Trx.createTrxName("printreport");
	
	public boolean printReport(int  record_ID, String reportname) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
				+ "FROM AD_Process "
				+ "WHERE Name='"+reportname+"'";;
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
		//System.out.println("test: ID: printed "+m_Name);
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
			para = new MPInstancePara(Env.getCtx(),instance.getAD_PInstance_ID(), 0);
			para.setParameterName("DocNO");
			//para.setP_Number(new BigDecimal(T_ProductionOrder_Trx_ID));
			//para.setP_String(documentno);
			//para.setInfo(documentno);
			//para.setP_String(documentno);
			//para.setInfo(M_Movement_ID);
			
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

		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo,
				"AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName(trxName), true);
		pp.startProcess(Env.getCtx(), m_pi, trx1);
		trx1.commit();
		trx1.close();
		//System.out.println("test: ID: printed ");
		return true;
	} // init
	
	
	private KeyNamePair[] getActivity() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		boolean isaccess = false;
		String sql1 = "select C_Activity_ID from T_Segment "
				+ "where isactive ='Y' and ad_user_id="+login_AD_User_ID
				+ " and ad_org_ID = "+AD_Org_ID;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		try
		{
			pstmt1 = DB.prepareStatement(sql1, null);
			//pstmt1.setInt(1, org.getKey());
			rs1 = pstmt1.executeQuery();

			if (rs1.next())
			{
				isaccess=true;
				
			}
			rs1.close();
			pstmt1.close();

		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, "getWarehouses", ex);
		}
		finally
		{
			DB.close(rs1, pstmt1);
			rs1 = null; pstmt1 = null;
		}
		
		String extq="";
		if(isaccess) {
			
			extq=" and C_Activity_ID in( select C_Activity_ID  "
					+ "      from  T_Segment where  isactive ='Y' "
					+ "and AD_User_ID =    "+login_AD_User_ID 
					+ " and ad_org_ID = "+AD_Org_ID
					+" ) ";
		}
		
		
		
		String sql = "" + "SELECT C_Activity_ID,name "
				+ " FROM  C_Activity  " 
				+ " WHERE  isActive='Y' and AD_Client_ID=" + AD_Client_ID 
				+" and (AD_Org_ID = " + AD_Org_ID+" or AD_Org_ID=0)"
				+ extq	
				+ " ORDER BY name";

		return DB.getKeyNamePairs(sql, true);
	}
	

}