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

/***********************************************************************
 * 																		*
 * @work- This form to create Inventory for one or more than one invoice  *
 * 																		*
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0       May 10 , 2017 									*
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;
import org.adempiere.webui.AdempiereWebUI;
import org.adempiere.webui.LayoutUtils;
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
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.panel.WAttachment;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MAttachment;
import org.compiere.model.MBPartner;
import org.compiere.model.MBankAccount;
import org.compiere.model.MCharge;
import org.compiere.model.MDiscountSchema;
import org.compiere.model.MDiscountSchemaBreak;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLocator;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRMA;
import org.compiere.model.MRMALine;
import org.compiere.model.MRefList;
import org.compiere.model.MRole;
import org.compiere.model.MUser;
import org.compiere.model.MWarehouse;
import org.compiere.model.X_M_RMAType;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.general.model.MInvoiceExt;
import org.sysnova.general.model.MInvoiceLineExt;
import org.sysnova.model.MInOutExt;
import org.sysnova.model.MInOutLineExt;
import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.UploadEvent;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Radio;

/*
 * Author: Ayesha
 */
public class WApproveRejectPOReturn extends CustomViewFormFactory
		implements IFormController, EventListener, ValueChangeListener {

	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;

	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	public ADForm getForm() {
		return form;
	}

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WApproveRejectPOReturn.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList invList = new ArrayList();
	private ArrayList invIDList = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

	private Groupbox grpSelectionPanel = new Groupbox();

	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName = "WPaymentForEachInvoice";

	int orgID = 0;
	int m_C_BPartner_ID = 0;

	private String info = "";

	Grid productLayout = new Grid();

	Grid grptotalPanelLayout = new Grid();
	Rows productRows = grptotalPanelLayout.newRows();
	Row productRow = null;
	Row productColRow = null;

	private Groupbox grptotalPanel = new Groupbox();
	Panel parameterPanel = new Panel();
	Panel summaryListPanel = new Panel();
	Panel totalPanel = new Panel();

	// =====Schedule Info========
	private Label orgLabel = new Label();
	// private WEditor orgField;
	private WTableDirEditor orgField;

	private Label bankAccLabel = new Label("Bank Account");
	// private Listbox bankAccField = new Listbox();

	private Label DocLabel = new Label("Document Type");
	private Listbox DocField = new Listbox();

	private Label trxDateLabel = new Label("Inventory Date");
	private WDateEditor trxDateField = new WDateEditor();

	private Label bpartnerLabel = new Label("Business Partner");// new Label("Business Partner");
	private WSearchEditor bpartnerField = null;

	private Label payAmtLabel = new Label("Inventory Amount");
	private WNumberEditor payAmtField = new WNumberEditor();

	private Label actualPayAmtLabel = new Label("Actual Inventory Amount");
	private WNumberEditor actualPayAmtField = new WNumberEditor("actualPayAmtField", false, false, true,
			DisplayType.Quantity, "");;

	private Label invLabel = new Label("Invoice");
	// private WSearchEditor invField = null;
	private Textbox invField = new Textbox();

	private Label payToLabel = new Label("Pay To");
	private Textbox payToField = new Textbox();

	private Label descLabel = new Label("Description");
	private Textbox descField = new Textbox();

	private Label billNoLabel = new Label("Ref. No");
	private Textbox billNoField = new Textbox();

	private Label invPayAmtLabel = new Label("Amount");
	private WNumberEditor invPayAmtField = new WNumberEditor("invPayAmtField", false, false, true, DisplayType.Quantity,
			"");

	private Label invTotalLabel = new Label("Invoice Amount");
	private Label invTotalField = new Label();

	private Label unpaid_invTotalLabel = new Label("Unallocated Amount");
	private Label unpaid_invTotalField = new Label();

	private Label salesRepLabel = new Label("User");// new Label("Sales Rep");
	private Label salesRepField = new Label();

	private Checkbox allSelectField = new Checkbox();

	int C_Bank_Account_ID = 0;
	int C_Activity_ID = 0;
	int AD_TrxOrg_ID = 0;
	int C_Invoice_ID = 0;
	int C_Charge_ID = 0;
	int AD_Org_ID = 0;
	int C_DocType_ID = 0;
	BigDecimal invPayamt = Env.ZERO;

	int statusID = 0;
	boolean isSave = false;
	String versionNo = "";

	String sa;
	Textbox amnt = new Textbox();
	BigDecimal total = Env.ZERO;
	BigDecimal t = Env.ZERO;
	BigDecimal gt = Env.ZERO;
	Checkbox cb = new Checkbox();
	boolean isAtLeastOneSelected;
	DecimalFormat df = new DecimalFormat("#,###.##");

	HashMap hm = new HashMap();
	////////////////////////////////////
	private Label salesRepField2 = new Label("");
	int loginUser_ID = 0;
	int AD_Client_ID = 0;
	int Sales_Rep_ID = 0;
	private WTableDirEditor bpartnerSearch = null;
	private Label instrumentLabel = new Label("Instr Type");
	private Listbox instrumentField = new Listbox();
	private Label instrDateLabel = new Label("Instrument Date");
	private WDateEditor instrDateField = new WDateEditor();
	private Label branchLabel = new Label("Branch");
	// private Listbox branchField = new Listbox();
	private Textbox branchField = new Textbox();
	int T_Bank_ID = 0;
	int T_BankBranch_ID = 0;
	String refno = "";
	private Button bFile = new Button();
	private Label bankLabel = new Label("Bank");
	private Listbox bankField = new Listbox();
	int tenderno = 0;
	int C_bank_ID = 0;
	int ad_ref_List_ID = 0;
	private MAttachment m_attachment = null;
	private Label createdQLabel = new Label("Date Range");
	private Datebox createdQFrom = new Datebox();
	private Datebox createdQTo = new Datebox();
	private Listbox regionListField = new Listbox();
	private Label regionLabel = new Label("Area");
	int region_ID = 0;
	private ArrayList invLabelList = new ArrayList();
	private ArrayList allInvList = new ArrayList();
	HashMap hm_bankAcct = new HashMap();
	int Selected_C_Bank_Account_ID = 0;
	private ArrayList m_bankAcctList = new ArrayList();

	int C_BP_Group_ID = 0;
	private Label bpgLabel = new Label("BP Group");
	private Listbox bpgField = new Listbox();

	private ArrayList m_printbtnList = new ArrayList();
	private ArrayList m_voidbtnList = new ArrayList();
	ArrayList reversebtnList = new ArrayList();
	/////////////////////////////////////////////////////////////
	private Label TotalLabel = new Label("Total Amount");
	private Label TotalField = new Label();

	private Groupbox grpTotal = new Groupbox();
	Panel TotalListPanel = new Panel();

	Grid TotalLayout = new Grid();
	Rows TotalRows = TotalLayout.newRows();
	Row TotalRow = null;
	BigDecimal totalAmt = Env.ZERO;
	Button attachmentBtn = null;
	private ArrayList m_attachmentList = new ArrayList();
	/////////////////////////////////////////////////////////////
	private Label typeLabel = new Label("RMA Type");
	private Listbox typeField = new Listbox();
	int rmaType_ID = 0;
	private Listbox locatorField = new Listbox();
	int M_Locator_ID = 0;
	int C_BPartner_ID = 0;

	private Label locLabel = new Label("Location");
	private Label locfield = new Label();
	//////////////////////////////////////////////////
	// ==========================================================

	public WApproveRejectPOReturn() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			loginUser_ID = Env.getAD_User_ID(Env.getCtx());
			AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
			AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());
			dynParameter();
			if (AD_Org_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Don't Login with * Organization .");
				return;
			}

			int StatusID = getStatusID();

			createMainPanel();
			createSelectionPanel();

			addInventory();
			allInvList = getAllInvList();
			for (int i = 0; i < allInvList.size(); i++) {
				int inv_ID = (Integer) allInvList.get(i);
				addInvINFO(inv_ID, i);
			}
			TotalField.setValue(df.format(totalAmt));

			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		// Date set to Login Date
		trxDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		instrDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));

		// Org
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		// BPartner
		int AD_Column_ID = 2893; // C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerField = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerField.addValueChangeListener(this);

		// BPartner
		/*
		 * int AD_Column_ID_inv = 3484; // C_BPartner.C_BPartner_ID MLookup lookupInv =
		 * MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID_inv,
		 * DisplayType.Search); invField = new WSearchEditor("C_Invoice_ID", true,
		 * false, true, lookupInv); invField.addValueChangeListener(this);
		 */

		MUser user = new MUser(Env.getCtx(), loginUser_ID, null);
		Env.setContext(Env.getCtx(), form.getWindowNo(), "C_BP_Group_ID", 0);
		String validationcode = " C_BPartner.isActive='Y' "
				+ "and (case when @C_BP_Group_ID@ > 0 then C_BPartner.C_BP_Group_ID = @C_BP_Group_ID@ "
				+ " else C_BPartner.C_BP_Group_ID is not null end )";
		MLookup partnerL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 2893 /* C_bpartner.C_bpartner_ID */,
				DisplayType.Table, Env.getLanguage(Env.getCtx()), "C_BPartner_ID", 200175 /* C_BPartner Customers */,
				false, "" + validationcode);
		bpartnerSearch = new WTableDirEditor("C_BPartner_ID", true, false, true, partnerL);
		bpartnerSearch.addValueChangeListener(this);

		df.setMaximumFractionDigits(2);
		df.setMinimumFractionDigits(2);

		getPriceLists();

	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		orgLabel.setValue("Org"); // 17 June 09

		Rows rows = null;
		Row row1 = null;

		Grid parameterLayout = new Grid();
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		grpSelectionPanel.setVisible(true);

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");
		// row1.setSpans("1,3");
		AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());
		orgField.setValue(AD_Org_ID);
		orgLabel.setStyle("font-weight: bold");
		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 3);
		ZKUpdateUtil.setHflex(orgField.getComponent(), "true");

		bpgLabel.setStyle("font-weight: bold");
		row1.appendCellChild(bpgLabel, 1);
		bpgField.setRows(1);
		bpgField.setMold("select");
		KeyNamePair[] bpgFieldKeyNamePair = getBPGroup();

		for (int i = 0; i < bpgFieldKeyNamePair.length; i++) {
			bpgField.appendItem(bpgFieldKeyNamePair[i].getName(), bpgFieldKeyNamePair[i]);
		}
		row1.appendCellChild(bpgField, 2);
		bpgField.setStyle("width:180px");
		bpgField.addActionListener(this);

		bpartnerLabel.setStyle("font-weight: bold");
		row1.appendCellChild(bpartnerLabel, 1);
		row1.appendCellChild(bpartnerSearch.getComponent(), 2);
		ZKUpdateUtil.setHflex(bpartnerSearch.getComponent(), "true");

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

		row1.appendCellChild(typeLabel, 1);
		row1.appendCellChild(typeField, 3);
		typeLabel.setStyle("font-weight: bold");
		typeField.setRows(1);
		typeField.setMold("select");
		KeyNamePair[] typeFieldKeyNamePair = getRMAType();

		for (int i = 0; i < typeFieldKeyNamePair.length; i++) {
			typeField.appendItem(typeFieldKeyNamePair[i].getName(), typeFieldKeyNamePair[i]);
		}
		typeField.addActionListener(this);
		typeField.setWidth("120px");

		// row1.appendCellChild(regionLabel,1);
		regionListField.setRows(1);
		regionListField.setMold("select");
		KeyNamePair[] regionListFieldKeyNamePair = getregion();

		for (int i = 0; i < regionListFieldKeyNamePair.length; i++) {
			regionListField.appendItem(regionListFieldKeyNamePair[i].getName(), regionListFieldKeyNamePair[i]);
		}
		// row1.appendCellChild(regionListField,2);
		regionListField.addActionListener(this);
		regionListField.setEnabled(true);
		regionListField.setWidth("150px");

		createdQLabel.setStyle("font-weight: bold");
		row1.appendCellChild(createdQLabel, 1);
		Hbox hbox = new Hbox();
		hbox.appendChild(createdQFrom);
		hbox.appendChild(createdQTo);
		row1.appendCellChild(hbox, 2);
		createdQFrom.addEventListener(Events.ON_CHANGE, this);
		createdQTo.addEventListener(Events.ON_CHANGE, this);

		row1.appendCellChild(locLabel, 1);
		locLabel.setStyle("font-weight:bold;font-size:11px");
		row1.appendCellChild(locfield, 2);

		int M_Warehouse_ID = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		int wareHouseId = M_Warehouse_ID;
		KeyNamePair[] locatorKeyNamePair = getLocators("" + wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
			// 22 March 10
			if (locatorKeyNamePair != null && locatorKeyNamePair.length == 2) {
				if (locatorKeyNamePair[i].getKey() != -1) {
					M_Locator_ID = locatorKeyNamePair[i].getKey();
				}
			}
		}
		if (locatorKeyNamePair != null && locatorKeyNamePair.length == 2) {
			locatorField.setSelectedIndex(1);
		}

		locatorField.setEnabled(false);

		/*
		 * 
		 * row1.appendCellChild(salesRepLabel,1);
		 * //salesRepLabel.setStyle("font-weight:bold;font-size:11px");
		 * row1.appendCellChild(salesRepField2,2);
		 * 
		 * Sales_Rep_ID=loginUser_ID; //Env.getAD_User_ID(Env.getCtx()); if(loginUser_ID
		 * == 0){ salesRepField2.setValue("System"); } if(loginUser_ID > 0){ MUser
		 * usr=new MUser(Env.getCtx(),Sales_Rep_ID,null);
		 * salesRepField2.setValue(usr.getValue()+"-"+usr.getName()); }
		 * 
		 * row1.appendCellChild(trxDateLabel,1);
		 * row1.appendCellChild(trxDateField.getComponent(),3);
		 * 
		 * 
		 * 
		 * row1 = rows.newRow(); row1.appendCellChild(bankAccLabel,1);
		 * bankAccField.setRows(1); bankAccField.setMold("select"); KeyNamePair[]
		 * bankAccFieldKeyNamePair = getBankAcc(); Object bankAccFieldvalue =null;
		 * getdefaultBankAcct_ID(); for (int i = 0; i < bankAccFieldKeyNamePair.length;
		 * i++) { bankAccField.appendItem(bankAccFieldKeyNamePair[i].getName(),
		 * bankAccFieldKeyNamePair[i]);
		 * 
		 * 
		 * bankAccFieldvalue= bankAccFieldKeyNamePair[i].getKey(); int
		 * Bank_Account_ID=Integer.valueOf( bankAccFieldvalue+"").intValue();
		 * 
		 * if(defaultBankAcct_ID ==Bank_Account_ID) { bankAccField.setSelectedIndex(i);
		 * C_Bank_Account_ID = Bank_Account_ID; }
		 * 
		 * } row1.appendCellChild(bankAccField,3); bankAccField.addActionListener(this);
		 * bankAccField.setStyle("width:250px");
		 * 
		 * 
		 * 
		 * 
		 * 
		 * instrumentField.setRows(1); instrumentField.setMold("select");
		 * instrumentField.setName("Instrument type");
		 * 
		 * 
		 * KeyNamePair[] refNamePair = getRef();
		 * 
		 * for (int i = 0; i < refNamePair.length; i++) {
		 * instrumentField.appendItem(refNamePair[i].getName(), refNamePair[i]); }
		 * 
		 * 
		 * 
		 * /* KeyNamePair[] shiftPair = null ; ArrayList<KeyNamePair> list = new
		 * ArrayList<KeyNamePair>(); list.add (new KeyNamePair(-1, "-Select-"));
		 * list.add(new KeyNamePair(1, "Check")); list.add(new KeyNamePair(2,
		 * "Credit Card")); list.add(new KeyNamePair(3, "Direct Deposit")); list.add(new
		 * KeyNamePair(4, "Direct Debit")); list.add(new KeyNamePair(5, "Account"));
		 * list.add(new KeyNamePair(6, "Cash"));
		 * 
		 * KeyNamePair[] retValue = new KeyNamePair[list.size()];
		 * list.toArray(retValue); shiftPair=retValue;
		 * 
		 * for (int i = 0; i < shiftPair.length; i++) {
		 * instrumentField.appendItem(shiftPair[i].getName(), shiftPair[i]); }
		 */

		/*
		 * row1.appendCellChild(instrumentLabel,1);
		 * row1.appendCellChild(instrumentField,3); instrumentField.setWidth("200px");
		 * instrumentField.addActionListener(this);
		 * instrumentField.addEventListener(Events.ON_SELECT, this);
		 * 
		 * 
		 * row1 = rows.newRow(); row1.setStyle("border-width:0.1px;background:#F0F8FF");
		 * 
		 * row1.appendCellChild(instrDateLabel,1);
		 * row1.appendCellChild(instrDateField.getComponent(),3);
		 * 
		 * 
		 * row1.appendCellChild(bankLabel,1); bankField.setRows(1);
		 * bankField.setMold("select"); KeyNamePair[] bankFieldKeyNamePair = getBank();
		 * 
		 * for (int i = 0; i < bankFieldKeyNamePair.length; i++) {
		 * bankField.appendItem(bankFieldKeyNamePair[i].getName(),
		 * bankFieldKeyNamePair[i]); } row1.appendCellChild(bankField,2);
		 * bankField.addActionListener(this); bankField.setStyle("width:250px");
		 * 
		 * 
		 * 
		 * row1.appendCellChild(branchLabel,1); row1.appendCellChild(branchField,3);
		 * branchField.setStyle("width:200px"); /*branchField.setRows(1);
		 * branchField.setMold("select"); KeyNamePair[] bKeyNamePair = getBankBranch();
		 * 
		 * for (int i = 0; i < bKeyNamePair.length; i++) {
		 * branchField.appendItem(bKeyNamePair[i].getName(), bKeyNamePair[i]); }
		 * row1.appendCellChild(branchField,2); branchField.addActionListener(this);
		 */

		/*
		 * row1 = rows.newRow();
		 * 
		 * row1.appendCellChild(billNoLabel,1); row1.appendCellChild(billNoField,3);
		 * billNoField.addEventListener(Events.ON_OK, this);
		 * billNoField.addEventListener(Events.ON_CHANGE, this);
		 * 
		 * row1.appendCellChild(invPayAmtLabel,1);
		 * row1.appendCellChild(invPayAmtField.getComponent(),2);
		 * //invPayAmtField.setValue(Env.ZERO);
		 * invPayAmtField.addValueChangeListener(this);
		 * 
		 * 
		 * descLabel.setValue("Remarks"); descField = new Textbox();
		 * descField.setValue(""); descField.setMultiline(true);
		 * row1.appendCellChild(descLabel,1); descField.setStyle("width:250px;");
		 * row1.appendCellChild(descField,3);
		 * row1.setStyle("border-width:0.1px;background:#F0F8FF");
		 * 
		 * row1 = rows.newRow(); bFile.setLabel(Msg.getMsg(Env.getCtx(),
		 * "FileImportFile")); bFile.setSclass("txt-btn");
		 * bFile.setTooltiptext(Msg.getMsg(Env.getCtx(), "FileImportFileInfo"));
		 * bFile.setUpload(AdempiereWebUI.getUploadSetting());
		 * bFile.addEventListener(Events.ON_UPLOAD, this);
		 * row1.appendCellChild(bFile,3);
		 * 
		 * /*
		 * 
		 * row1.appendChild(DocLabel); DocField.setRows(1); DocField.setMold("select");
		 * KeyNamePair[] DocFieldKeyNamePair = getDocType();
		 * 
		 * for (int i = 0; i < DocFieldKeyNamePair.length; i++) {
		 * DocField.appendItem(DocFieldKeyNamePair[i].getName(),
		 * DocFieldKeyNamePair[i]); } row1.appendChild(DocField);
		 * DocField.addActionListener(this); DocField.setStyle("width:100px");
		 * 
		 * row1.appendChild(trxDateLabel);
		 * row1.appendChild(trxDateField.getComponent());
		 * 
		 * row1.appendChild(billNoLabel); row1.appendChild(billNoField);
		 * billNoField.addEventListener(Events.ON_OK, this);
		 * billNoField.addEventListener(Events.ON_CHANGE, this);
		 * 
		 * row1 = rows.newRow();
		 * 
		 * row1.appendChild(invLabel); // row1.appendChild(invField.getComponent());
		 * row1.appendChild(invField); invField.setWidth("200px");
		 * invField.addEventListener(Events.ON_OK, this);
		 * invField.addEventListener(Events.ON_CHANGE, this);
		 * 
		 * //row1.appendChild(salesRepLabel); //row1.appendChild(salesRepField);
		 * 
		 * row1.appendChild(invTotalLabel); row1.appendChild(invTotalField);
		 * 
		 * row1.appendChild(unpaid_invTotalLabel);
		 * row1.appendChild(unpaid_invTotalField);
		 * 
		 * row1.appendChild(invPayAmtLabel);
		 * row1.appendChild(invPayAmtField.getComponent());
		 * //invPayAmtField.setValue(Env.ZERO);
		 * invPayAmtField.addValueChangeListener(this);
		 * 
		 * row1.appendChild(payAmtLabel); row1.appendChild(payAmtField.getComponent());
		 * payAmtField.setValue(Env.ZERO); payAmtField.setReadWrite(false);
		 * 
		 * Grid parameterLayout2 = new Grid(); parameterLayout2.setHeight("100%");
		 * parameterPanel.appendChild(parameterLayout2); rows =
		 * parameterLayout2.newRows(); row1 = rows.newRow();
		 * 
		 * //Description descLabel.setValue("Description"); descField = new Textbox();
		 * descField.setValue(""); descField.setMultiline(true);
		 * row1.appendChild(descLabel); descField.setStyle("width:950px;left:0%");
		 * parameterLayout2.setVisible(true); row1.appendChild(descField);
		 */

		confirmPanel.setEnabled("Ok", true);

		if (M_Locator_ID > 0) {
			MLocator loc = new MLocator(Env.getCtx(), M_Locator_ID, null);
			locfield.setValue("" + loc.getValue());
		}

	} // createSelectionPanel

	private Grid totalgrid = new Grid();
	Rows prows1 = totalgrid.newRows();
	Row topRow1 = null;

	int defaultBankAcct_ID = 0;

	private void getdefaultBankAcct_ID() {
		BigDecimal alloacted = Env.ZERO;

		String sql = " Select C_BankAccount_ID,b.name||'-'||accountno as bankAcc from C_BankAccount ba "
				+ " join C_Bank b on (b.C_Bank_ID=ba.C_Bank_ID) " + " where ba.ad_client_id=" + AD_Client_ID
				+ " and ba.AD_Org_ID=" + AD_Org_ID + "" + " and ba.isdefault ='Y' "

				// + " and ba.M_Warehouse_ID="+M_Warehouse_ID
				+ " order by bankAcc ";

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			if (rs.next()) {

				defaultBankAcct_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}

	}

	private KeyNamePair[] getBankAcc() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_BankAccount_ID,b.name||'-'||accountno as bankAcc from C_BankAccount ba "
				+ " join C_Bank b on (b.C_Bank_ID=ba.C_Bank_ID) " + " where ba.ad_client_id=" + AD_Client_ID
				+ " and ba.AD_Org_ID=" + AD_Org_ID
				// + " and ba.M_Warehouse_ID="+M_Warehouse_ID
				+ " order by bankAcc ";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getBankAccDefault() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_BankAccount_ID,b.name||'-'||accountno as bankAcc from C_BankAccount ba "
				+ " join C_Bank b on (b.C_Bank_ID=ba.C_Bank_ID) " + " where ba.ad_client_id=" + AD_Client_ID
				+ " and ba.AD_Org_ID=" + AD_Org_ID + "" + " and ba.isdefault ='Y' "

				// + " and ba.M_Warehouse_ID="+M_Warehouse_ID
				+ " order by bankAcc ";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getRef() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select ls.AD_Ref_List_ID, ls.name " + " from AD_Ref_List ls "
				+ "join AD_Reference ref on(ref.AD_Reference_ID=ls.AD_Reference_ID) "
				+ "  where  ls.AD_Reference_ID=214 and ls.isactive ='Y' ";
		// + " and ba.M_Warehouse_ID="+M_Warehouse_ID
		// + " order by bankAcc ";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getBankBranch() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select C_BankAccount_ID,b.name||'-'||accountno as bankAcc from C_BankAccount ba "
				+ " join C_Bank b on (b.C_Bank_ID=ba.C_Bank_ID) " + " where ba.ad_client_id=" + AD_Client_ID
				+ " and ba.AD_Org_ID=" + AD_Org_ID
				// + " and ba.M_Warehouse_ID="+M_Warehouse_ID
				+ " order by bankAcc ";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getBank() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		// int M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");

		String sql = " Select b.C_Bank_ID,b.name " + " from C_Bank b  " + " where b.ad_client_id=" + AD_Client_ID
				+ " and b.AD_Org_ID=" + AD_Org_ID + " order by b.name  ";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getDocType() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_DocType_ID,name from C_DocType "
				// + " where docbasetype in ('APP','ARR') and ad_client_id="+AD_Client_ID
				+ " where docbasetype in ('ARR') and ad_client_id=" + AD_Client_ID + " order by name ";

		return DB.getKeyNamePairs(sql, true);
	}

	private int getIUIDocType() {

		C_DocType_ID = 0;

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_DocType_ID,name from C_DocType " + " where docbasetype in ('MMI') "
				+ " and name like '%Sample%' " + "and ad_client_id=" + AD_Client_ID // ARR
				+ " order by name ";

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			if (rs.next()) {

				C_DocType_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return C_DocType_ID;

	}

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		form.getChildren().clear();

		m_selectionList.clear();

		// grpSelectionPanel.setStyle("width:98%;position:absolute; top:0%;
		// overflow:auto");
		form.appendChild(grpSelectionPanel);
		form.setTooltiptext("www.sysnova.com");

		Caption c1 = new Caption("RMA");
		// grpSelectionPanel.appendChild(c1);
		form.appendChild(grpSelectionPanel);

		Caption title2 = new Caption("RMA");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:77%; width:100%;left:0%;position:absolute; overflow:auto");
		form.appendChild(grptotalPanel);

		grpTotal.setStyle("height:10%;overflow:auto;position:absolute;width:85%;top:88%;");
		// form.appendChild(grpTotal);

		confirmPanel.setStyle("height:30px; width:12.5%;top:90%; position:absolute; right:2%;overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);

	} // createMainPanel

	Label lblPayno = new Label("RMA No");
	Label lblDate = new Label("RMA Date");
	Label ccode = new Label("BP Code");
	Label cname = new Label("BP Name");
	Label lblInstrDate = new Label("Instrument Date");
	Label lblammount = new Label("Amount");
	// Label lblwarehouse = new Label("Inventory Warehouse");
//	Label lblattachment = new Label("Attachment");
	Label lblDocType = new Label("Document Type");
	Label lblRMAType = new Label("RMA Type");
	Label lblSalesRep = new Label("Sales Rep.");
	Label totalAmtLabel = new Label("Total");

	String orderBy = null;
	int lblPayno_asc = 0;
	int lblDate_asc = 0;
	int ccode_asc = 0;
	int cname_asc = 0;
	int lblammount_asc = 0;
	int lblInstrDate_asc = 0;

	int lblDocType_asc = 0;
	int lblRMAType_asc = 0;
	int lblSalesRep_asc = 0;
	int totalAmtLabel_asc = 0;

	public void addInventory() {
		if (productColRow != null) {
			productColRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}

		grptotalPanel.getChildren().clear();
		m_selectionList.clear();
		invList.clear();
		invIDList.clear();
		hm.clear();
		hm_bankAcct.clear();
		invLabelList.clear();
		allInvList.clear();
		allSelectField.setSelected(false);
		m_bankAcctList.clear();

		m_printbtnList.clear();
		m_voidbtnList.clear();
		reversebtnList.clear();
		m_attachmentList.clear();

		// gross_productList.clear();

		Caption title2 = new Caption("RMA");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:96%; width:100%;overflow:auto");
		summaryListPanel.appendChild(grptotalPanelLayout);

		productColRow = productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
		Label t = new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(allSelectField, 1);
		allSelectField.addActionListener(this);

		// lblPayno=new Label("Inventory No");
		lblPayno.setStyle("font-weight:bold;color:blue;cursor: pointer; text-decoration: underline;");
		productColRow.appendCellChild(lblPayno, 3);
		lblPayno.addEventListener(Events.ON_CLICK, this);
		// lblDate=new Label("Inventory Date");
		lblDate.setStyle("font-weight:bold;color:blue;cursor: pointer; text-decoration: underline;");
		productColRow.appendCellChild(lblDate, 2);
		lblDate.addEventListener(Events.ON_CLICK, this);

		lblDocType.setStyle("font-weight:bold;color:blue;cursor: pointer; text-decoration: underline;");
		productColRow.appendCellChild(lblDocType, 2);
		lblDocType.addEventListener(Events.ON_CLICK, this);

		lblRMAType.setStyle("font-weight:bold;color:blue;cursor: pointer; text-decoration: underline;");
		productColRow.appendCellChild(lblRMAType, 2);
		lblRMAType.addEventListener(Events.ON_CLICK, this);

		lblSalesRep.setStyle("font-weight:bold;color:blue;cursor: pointer; text-decoration: underline;");
		productColRow.appendCellChild(lblSalesRep, 2);
		lblSalesRep.addEventListener(Events.ON_CLICK, this);

		// lblwarehouse.setStyle("font-weight:bold;color:blue;cursor: pointer;
		// text-decoration: underline;");
		// lblwarehouse.setStyle("font-weight:bold;color:blue;cursor: pointer;");
		// productColRow.appendCellChild(lblwarehouse, 2);
		// lblwarehouse.addEventListener(Events.ON_CLICK, this);

		// ccode=new Label("Customer Code");
		ccode.setStyle("font-weight:bold;color:blue;cursor: pointer; text-decoration: underline;");
		productColRow.appendCellChild(ccode, 2);
		ccode.addEventListener(Events.ON_CLICK, this);
		// t=new Label("Customer Name");
		cname.setStyle("font-weight:bold;color:blue;cursor: pointer; text-decoration: underline;");
		productColRow.appendCellChild(cname, 3);
		cname.addEventListener(Events.ON_CLICK, this);

		totalAmtLabel.setStyle("font-weight:bold;color:blue;cursor: pointer; text-decoration: underline;");
		productColRow.appendCellChild(totalAmtLabel, 2);
		totalAmtLabel.addEventListener(Events.ON_CLICK, this);

		t = new Label("Remarks");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 2);

		// lblattachment.setStyle("font-weight:bold;color:blue");
		// productColRow.appendCellChild(lblattachment, 2);

		t = new Label("Print");
		t.setStyle("font-weight:bold;color:blue");
		// productColRow.appendCellChild(t,1);

		t = new Label("Void");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 1);

		if (TotalRows != null) {
			TotalRows.getChildren().clear();
		}
		if (TotalRow != null) {
			TotalRow.getChildren().clear();
		}
		if (TotalListPanel != null) {
			TotalListPanel.getChildren().clear();
		}

		// TotalListPanel.getChildren().clear();
		grpTotal.getChildren().clear();
		grpTotal.appendChild(TotalListPanel);
		TotalListPanel.appendChild(TotalLayout);
		TotalRow = TotalRows.newRow();
		TotalLabel.setStyle("font-weight: bold");
		TotalRow.appendCellChild(TotalLabel.rightAlign(), 10);
		TotalRow.appendCellChild(TotalField.rightAlign(), 2);
		totalAmt = Env.ZERO;
		TotalField.setValue(df.format(totalAmt));
		TotalField.setStyle("font-weight: bold");

	}

	private void addInvINFO(int inv_ID, int sl) {
		productColRow = productRows.newRow();

		if (sl % 2 == 0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");

		cb = new Checkbox();
//		cb.setSelected(true);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productColRow.appendCellChild(cb, 1);

		Vector line = new Vector();

		// MInventory inv = new MInventory(Env.getCtx(), inv_ID, null);
		MRMA mRma = new MRMA(Env.getCtx(), inv_ID, null);
		// MUser usr=new MUser(Env.getCtx(),inv.getSalesRep_ID(),null);

		// DateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy HH:mm:ss a");
		DateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
		Timestamp date = null;
		if (mRma.get_Value("ReturnDate") != null) {
			date = (Timestamp) mRma.get_Value("ReturnDate");
		} else {
			date = mRma.getCreated();
		}

		String datePay = dateFormat.format(date); // mRma.getCreated()

		MBPartner bp = new MBPartner(Env.getCtx(), mRma.getC_BPartner_ID(), null);

		String aa = "";

		aa = mRma.getDocumentNo();
		Label payLabel = new Label(aa);
		productColRow.appendCellChild(payLabel, 3);
		payLabel.addEventListener(Events.ON_CLICK, this);
		payLabel.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color:blue");
		invLabelList.add(payLabel);

		aa = datePay;
		productColRow.appendCellChild(new Label(aa), 2);

		MDocType doctype = new MDocType(Env.getCtx(), mRma.getC_DocType_ID(), null);
		aa = "" + doctype.getName();
		productColRow.appendCellChild(new Label(aa), 2);

		X_M_RMAType rmaType = new X_M_RMAType(Env.getCtx(), mRma.getM_RMAType_ID(), null);
		aa = "" + rmaType.getName();
		productColRow.appendCellChild(new Label(aa), 2);

		MUser usr = new MUser(Env.getCtx(), mRma.getSalesRep_ID(), null);
		aa = "" + usr.getName();
		productColRow.appendCellChild(new Label(aa), 2);

		if (mRma.getC_BPartner_ID() > 0) {
			aa = String.valueOf(bp.getValue());
			productColRow.appendCellChild(new Label(aa), 2);

			aa = String.valueOf(bp.getName());
			productColRow.appendCellChild(new Label(aa), 3);

		} else {
			aa = "";
			productColRow.appendCellChild(new Label(aa), 2);

			aa = "";
			productColRow.appendCellChild(new Label(aa), 3);
		}
		aa = "" + df.format((BigDecimal) totamtList.get(sl));
		productColRow.appendCellChild(new Label(aa).rightAlign(), 2);

		aa = mRma.getDescription();
		productColRow.appendCellChild(new Label(aa), 2);

		attachmentBtn = new Button("Attachment");
		attachmentBtn.setTooltiptext("Press For Attachment.");
		attachmentBtn.addEventListener(Events.ON_CLICK, this);
		attachmentBtn.setImage(ThemeManager.getThemeResource("images/Attachment16.png"));
		// attachmentBtn.setEnabled(false);
		attachmentBtn.setStyle("height: 7.5px; width:120px;font-size:12px;font-weight:bold;color:#380000");
		// productColRow.appendCellChild(attachmentBtn,2);
		attachmentBtn.setEnabled(false);
		m_attachmentList.add(attachmentBtn);

		Button addBtn1 = new Button("Print");
		String tooltiptext = "Print Report .";
		addBtn1.setTooltiptext(tooltiptext);
		addBtn1.addEventListener(Events.ON_CLICK, this);
		addBtn1.setStyle("height: 20px; width:70px; left:01px; color: red;font-weight:bold");
		// addBtn1.setImage(ThemeManager.getThemeResource("images/Delete24.png"));
		addBtn1.setEnabled(false);
		// productColRow.appendCellChild(addBtn1,1);
		m_printbtnList.add(addBtn1);

		Button voidBtn = new Button("Void");
		String tooltiptext1 = "Void Inventory .";
		voidBtn.setTooltiptext(tooltiptext1);
		voidBtn.addEventListener(Events.ON_CLICK, this);
		voidBtn.setStyle("height: 20px; width:60px; left:01px; color: red;font-weight:bold");
		// addBtn1.setImage(ThemeManager.getThemeResource("images/Delete24.png"));
		voidBtn.setEnabled(false);
		productColRow.appendCellChild(voidBtn, 1);
		m_voidbtnList.add(voidBtn);

		line.add(mRma.getC_BPartner_ID());
		line.add(mRma.getCreatedBy());
		line.add(mRma.getDescription());

		// hm.put(inv_ID, line);

	} // addDisplay

	private BigDecimal getUnAllocatedAmount(int C_Invoice_ID) {
		BigDecimal alloacted = Env.ZERO;

		String sql = " Select abs(sum(al.amount+writeoffamt))" + " from 	C_invoice inv"
				+ " join C_AllocationLine al on (inv.C_Invoice_ID=al.C_invoice_ID)"
				+ " join C_AllocationHdr ah on (ah.C_AllocationHdr_ID=al.C_AllocationHdr_ID)"
				+ " where inv.C_Invoice_ID=" + C_Invoice_ID + " and ah.docstatus in ('CO','CL','DR') ";

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(1) != null)
					alloacted = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return alloacted;
	}

	ArrayList totamtList = new ArrayList();

	private ArrayList getAllInvList() {
		ArrayList data1 = new ArrayList();
		totamtList.clear();
		String extrawheresql = "";

		Date date = null;
		Timestamp createdFrom = null;

		if (createdQFrom.getValue() != null) {
			date = createdQFrom.getValue();
			createdFrom = new Timestamp(date.getTime());
			extrawheresql = extrawheresql + " and rma.ReturnDate >=  '" + createdFrom + "' ";
		}

		Timestamp createdTo = null;
		if (createdQTo.getValue() != null) {
			date = createdQTo.getValue();
			createdTo = new Timestamp(date.getTime());
			extrawheresql = extrawheresql + " and rma.ReturnDate <=  '" + createdTo + "' ";
		}

		if (C_BPartner_ID > 0) {

			extrawheresql = extrawheresql + " and rma.C_Bpartner_ID = " + C_BPartner_ID + " ";
		}

		if (region_ID > 0) {

			extrawheresql = extrawheresql + " and rma.C_Bpartner_ID in " + AreaCustomerQuery();
			/*
			 * + "( select c.c_bpartner_ID from t_customerassignment c" +
			 * " join c_salesregion sr on(sr.C_salesregion_id = c.territory_id ) " +
			 * " where  sr.parentsalesregion_id= "+region_ID+" )";
			 */

		}
		if (C_BP_Group_ID > 0) {
			extrawheresql = extrawheresql + " and bp.C_BP_Group_ID =" + C_BP_Group_ID + " ";
		}
		if (rmaType_ID > 0) {
			extrawheresql = extrawheresql + " and rma.M_rmaType_ID=" + rmaType_ID + " ";
		}

		String sqlOrderBy = "";

		if (orderBy != null && orderBy.equals("lblDate")) {
			sqlOrderBy = " rma.ReturnDate asc ";
			if (lblDate_asc == 1)
				sqlOrderBy = " rma.ReturnDate desc";
		} else if (orderBy != null && orderBy.equals("ccode")) {
			sqlOrderBy = " bp.value asc ";
			if (ccode_asc == 1)
				sqlOrderBy = " bp.value desc";
		} else if (orderBy != null && orderBy.equals("cname")) {
			sqlOrderBy = " bp.name asc ";
			if (cname_asc == 1)
				sqlOrderBy = " bp.name desc";
		} else if (orderBy != null && orderBy.equals("lblPayno")) {
			sqlOrderBy = " rma.DocumentNo asc ";
			if (lblPayno_asc == 1)
				sqlOrderBy = " rma.DocumentNo desc";
		} else if (orderBy != null && orderBy.equals("lblDocType")) {
			sqlOrderBy = " rma.C_Doctype_ID asc ";
			if (lblDocType_asc == 1)
				sqlOrderBy = " rma.C_Doctype_ID desc";
		} else if (orderBy != null && orderBy.equals("lblRMAType")) {
			sqlOrderBy = " rma.M_RMAType_ID asc ";
			if (lblRMAType_asc == 1)
				sqlOrderBy = " rma.M_RMAType_ID desc";
		} else if (orderBy != null && orderBy.equals("lblSalesRep")) {
			sqlOrderBy = " rma.SalesRep_ID asc ";
			if (lblSalesRep_asc == 1)
				sqlOrderBy = " rma.SalesRep_ID desc";
		} else if (orderBy != null && orderBy.equals("totalAmtLabel")) {
			sqlOrderBy = " tamt asc ";
			if (totalAmtLabel_asc == 1)
				sqlOrderBy = " tamt desc";
		}

		else {
			sqlOrderBy = " rma.DocumentNo ";
		}

		String sql = " Select rma.M_RMA_ID, coalesce(sum(cl.priceentered*rln.qty),0) as tamt"
				//+ " coalesce ( sum((rln.qty*rln.amt)+( (rln.qty*rln.amt)*(coalesce(tx.rate,0)/100) )) , 0 ) as tamt "
				+ " from 	M_RMA rma" + " join M_RMALine rln on(rln.M_RMA_ID =rma.M_RMA_ID) "
				+ " join M_Product mp on(rln.M_Product_ID = mp.M_Product_ID) "
				//+ "	left join C_Tax tx on (mp.C_TaxCategory_ID = tx.C_TaxCategory_ID"
				//+ " and tx.isSalesTax='Y' and tx.isActive='Y' ) "
				+" JOIN M_inoutline ill ON ill.M_inoutline_ID = rln.M_inoutline_ID "
				+ " JOIN C_Orderline cl  ON cl.C_Orderline_ID = ill.C_Orderline_ID "
				+ "left join C_Bpartner bp on ( bp.C_Bpartner_ID= rma.C_Bpartner_ID) " + " where rma.AD_Org_ID = "
				+ AD_Org_ID + " and rma.Docstatus='CO' "
				+ " and rma.M_RMA_ID not in  (select coalesce(M_RMA_ID,0) from M_inout )"
		// + "group by rma.M_RMA_ID "
		;

		if (extrawheresql != null && !extrawheresql.isBlank()) {

			sql = sql + extrawheresql;
		}
		sql = sql + "group by  rma.M_RMA_ID ";

		sql = sql + " order by " + sqlOrderBy;// pay.DocumentNo ";

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		pstmt = DB.prepareStatement(sql.toString(), null);

		try {
			rs = pstmt.executeQuery();
			while (rs.next()) {
				data1.add(rs.getInt(1));
				totamtList.add(rs.getBigDecimal(2));
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return data1;
	}

	private int invOrgCheckWithGivenOrg(int invID) {
		int ad_org_id = 0;

		String sql = " Select inv.AD_org_ID" + " from 	C_invoice inv" + " where inv.C_Invoice_ID=" + invID
				+ " and inv.AD_Org_ID in " + " (WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS ( "
				+ " SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id = " + AD_Org_ID + " UNION "
				+ " SELECT org.ad_org_id, org.parent_org_id " + " FROM included_ad_orginfo orgr, ad_orginfo org "
				+ " WHERE orgr.ad_org_id = org.parent_org_id) " + " SELECT ad_org_id " + " FROM included_ad_orginfo) ";

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while (rs.next()) {
				ad_org_id = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return ad_org_id;
	}

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (m_bankAcctList.contains(source)) {

			int loc = m_bankAcctList.indexOf(source);
			Listbox bankAccField = (Listbox) m_bankAcctList.get(loc);

			ListItem listItembankAcc = bankAccField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			Selected_C_Bank_Account_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				Selected_C_Bank_Account_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}

			if (Selected_C_Bank_Account_ID > 0) {
				int C_Payment_ID = (Integer) allInvList.get(loc);
				hm_bankAcct.put(C_Payment_ID, Selected_C_Bank_Account_ID);
			}
		} // ===========for attachement
		else if (source == typeField) {
			rmaType_ID = 0;
			ListItem listitemType = typeField.getSelectedItem();
			KeyNamePair typeFieldKeyNamePair = null;
			Object typeFieldvalue = null;

			if (listitemType != null) {
				typeFieldKeyNamePair = (KeyNamePair) listitemType.getValue();
				typeFieldvalue = typeFieldKeyNamePair.getKey();
				rmaType_ID = Integer.valueOf(typeFieldvalue + "").intValue();
			}
			addInventory();

			allInvList = getAllInvList();
			for (int i = 0; i < allInvList.size(); i++) {
				int C_Payment_ID = (Integer) allInvList.get(i);
				addInvINFO(C_Payment_ID, i);
			}
		} else if (source == lblDocType) {

			orderBy = "lblDocType";

			if (lblDocType_asc == 0)
				lblDocType_asc = 1;
			else
				lblDocType_asc = 0;

			addInventory();

			allInvList = getAllInvList();
			for (int i = 0; i < allInvList.size(); i++) {
				int C_Payment_ID = (Integer) allInvList.get(i);
				addInvINFO(C_Payment_ID, i);
			}
			TotalField.setValue(df.format(totalAmt));
		} else if (source == lblRMAType) {

			orderBy = "lblRMAType";

			if (lblRMAType_asc == 0)
				lblRMAType_asc = 1;
			else
				lblRMAType_asc = 0;

			addInventory();

			allInvList = getAllInvList();
			for (int i = 0; i < allInvList.size(); i++) {
				int C_Payment_ID = (Integer) allInvList.get(i);
				addInvINFO(C_Payment_ID, i);
			}
			TotalField.setValue(df.format(totalAmt));
		} else if (source == lblSalesRep) {

			orderBy = "lblSalesRep";

			if (lblSalesRep_asc == 0)
				lblSalesRep_asc = 1;
			else
				lblSalesRep_asc = 0;

			addInventory();

			allInvList = getAllInvList();
			for (int i = 0; i < allInvList.size(); i++) {
				int C_Payment_ID = (Integer) allInvList.get(i);
				addInvINFO(C_Payment_ID, i);
			}
			TotalField.setValue(df.format(totalAmt));
		} else if (source == lblSalesRep) {

			orderBy = "lblSalesRep";

			if (lblSalesRep_asc == 0)
				lblSalesRep_asc = 1;
			else
				lblSalesRep_asc = 0;

			addInventory();

			allInvList = getAllInvList();
			for (int i = 0; i < allInvList.size(); i++) {
				int C_Payment_ID = (Integer) allInvList.get(i);
				addInvINFO(C_Payment_ID, i);
			}
			TotalField.setValue(df.format(totalAmt));
		} else if (source == totalAmtLabel) {

			orderBy = "totalAmtLabel";

			if (totalAmtLabel_asc == 0)
				totalAmtLabel_asc = 1;
			else
				totalAmtLabel_asc = 0;

			addInventory();

			allInvList = getAllInvList();
			for (int i = 0; i < allInvList.size(); i++) {
				int C_Payment_ID = (Integer) allInvList.get(i);
				addInvINFO(C_Payment_ID, i);
			}
			TotalField.setValue(df.format(totalAmt));
		} else if (source == ccode) {

			orderBy = "ccode";

			if (ccode_asc == 0)
				ccode_asc = 1;
			else
				ccode_asc = 0;

			addInventory();

			allInvList = getAllInvList();
			for (int i = 0; i < allInvList.size(); i++) {
				int C_Payment_ID = (Integer) allInvList.get(i);
				addInvINFO(C_Payment_ID, i);
			}
			TotalField.setValue(df.format(totalAmt));

		} else if (source == cname) {

			orderBy = "cname";

			if (cname_asc == 0)
				cname_asc = 1;
			else
				cname_asc = 0;

			addInventory();

			allInvList = getAllInvList();
			for (int i = 0; i < allInvList.size(); i++) {
				int C_Payment_ID = (Integer) allInvList.get(i);
				addInvINFO(C_Payment_ID, i);
			}
			TotalField.setValue(df.format(totalAmt));

		} else if (source == lblPayno) {

			orderBy = "lblPayno";

			if (lblPayno_asc == 0)
				lblPayno_asc = 1;
			else
				lblPayno_asc = 0;

			addInventory();

			allInvList = getAllInvList();
			for (int i = 0; i < allInvList.size(); i++) {
				int C_Payment_ID = (Integer) allInvList.get(i);
				addInvINFO(C_Payment_ID, i);
			}
			TotalField.setValue(df.format(totalAmt));

		} else if (source == lblInstrDate) {

			orderBy = "lblInstrDate";

			if (lblInstrDate_asc == 0)
				lblInstrDate_asc = 1;
			else
				lblInstrDate_asc = 0;

			addInventory();

			allInvList = getAllInvList();
			for (int i = 0; i < allInvList.size(); i++) {
				int C_Payment_ID = (Integer) allInvList.get(i);
				addInvINFO(C_Payment_ID, i);
			}
			TotalField.setValue(df.format(totalAmt));

		} else if (source == lblammount) {

			orderBy = "lblammount";

			if (lblammount_asc == 0)
				lblammount_asc = 1;
			else
				lblammount_asc = 0;

			addInventory();

			allInvList = getAllInvList();
			for (int i = 0; i < allInvList.size(); i++) {
				int C_Payment_ID = (Integer) allInvList.get(i);
				addInvINFO(C_Payment_ID, i);
			}
			TotalField.setValue(df.format(totalAmt));
		} else if (m_printbtnList.contains(source)) {

			int loc = m_printbtnList.indexOf(source);
			int C_Payment_ID = (Integer) allInvList.get(loc);

			Checkbox cb = (Checkbox) m_selectionList.get(loc);
			if (cb.isSelected() == false) {
				FDialog.error(m_WindowNo, form, "Error", "Select Record to Print .");
				confirmPanel.setEnabled("Ok", true);
				return;
			}
			MInventory pay = new MInventory(Env.getCtx(), C_Payment_ID, get_TrxName());

			try {
				FDialog.ask(m_WindowNo, form, "Print", "Do you want to Print Inventory- " + pay.getDocumentNo() + "?",
						new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {
									try {
										printPayment(pay.getC_DocType_ID(), C_Payment_ID, pay.getDocumentNo());
									} catch (Exception e) {
										// TODO: handle exception
									}
								}
							}
						});
			} catch (Exception e1) {
				// TODO: handle exception
			}
		} else if (reversebtnList.contains(source)) {

			int loc = reversebtnList.indexOf(source);
			int C_Payment_ID = (Integer) allInvList.get(loc);

			Checkbox cb = (Checkbox) m_selectionList.get(loc);
			if (cb.isSelected() == false) {
				FDialog.error(m_WindowNo, form, "Error", "Select Record to Reverse .");
				confirmPanel.setEnabled("Ok", true);
				return;
			}
			MInventory pay = new MInventory(Env.getCtx(), C_Payment_ID, get_TrxName());

			Listbox reverseentryItem = (Listbox) reversebtnList.get(loc);
			ListItem listItemwareHouse = reverseentryItem.getSelectedItem();
			Object wareHouseFieldvalue = null;
			KeyNamePair wareHouseFieldvalueKeyNamePair = null;
			int reverseno = 0;

			if (listItemwareHouse != null) {
				wareHouseFieldvalueKeyNamePair = (KeyNamePair) listItemwareHouse.getValue();
				wareHouseFieldvalue = wareHouseFieldvalueKeyNamePair.getKey();
				reverseno = Integer.valueOf(wareHouseFieldvalue + "").intValue();
			}

			if (reverseno > 0) {

				if (reverseno == 1) {

					try {
						FDialog.ask(m_WindowNo, form, "Reverse Correct Confirmation",
								"Do you want to reverse Inventory- " + pay.getDocumentNo() + " ?",
								new Callback<Boolean>() {

									@Override
									public void onCallback(Boolean result) {
										if (result) {
											try {
												Reverse_Correct(C_Payment_ID);
											} catch (Exception e) {
												// TODO: handle exception
											}
										} else {

											reverseentryItem.removeAllItems();
											KeyNamePair[] shiftPair2 = null;
											ArrayList<KeyNamePair> list2 = new ArrayList<KeyNamePair>();
											list2.add(new KeyNamePair(-1, "-Select-"));
											list2.add(new KeyNamePair(1, "Reverse Correct"));// Own Vehicle"));
											list2.add(new KeyNamePair(2, "Reverse Accrual"));
											KeyNamePair[] retValue2 = new KeyNamePair[list2.size()];
											list2.toArray(retValue2);
											shiftPair2 = retValue2;

											for (int i = 0; i < shiftPair2.length; i++) {
												reverseentryItem.appendItem(shiftPair2[i].getName(), shiftPair2[i]);
											}
										}
									}
								});
					} catch (Exception e1) {
						// TODO: handle exception
					}

				} else {

					try {
						FDialog.ask(m_WindowNo, form, "Reverse Accrual Confirmation",
								"Do you want to reverse Inventory- " + pay.getDocumentNo() + " ?",
								new Callback<Boolean>() {

									@Override
									public void onCallback(Boolean result) {
										if (result) {
											try {
												Reverse_Accrual(C_Payment_ID);
											} catch (Exception e) {
												// TODO: handle exception
											}
										} else {

											reverseentryItem.removeAllItems();
											KeyNamePair[] shiftPair2 = null;
											ArrayList<KeyNamePair> list2 = new ArrayList<KeyNamePair>();
											list2.add(new KeyNamePair(-1, "-Select-"));
											list2.add(new KeyNamePair(1, "Reverse Correct"));// Own Vehicle"));
											list2.add(new KeyNamePair(2, "Reverse Accrual"));
											KeyNamePair[] retValue2 = new KeyNamePair[list2.size()];
											list2.toArray(retValue2);
											shiftPair2 = retValue2;

											for (int i = 0; i < shiftPair2.length; i++) {
												reverseentryItem.appendItem(shiftPair2[i].getName(), shiftPair2[i]);
											}
										}
									}
								});
					} catch (Exception e1) {
						// TODO: handle exception
					}
				}
			}
			reverseno = 0;
		} else if (m_voidbtnList.contains(source)) {

			int loc = m_voidbtnList.indexOf(source);
			int rma_ID = (Integer) allInvList.get(loc);

			Checkbox cb = (Checkbox) m_selectionList.get(loc);
			if (cb.isSelected() == false) {
				FDialog.error(m_WindowNo, form, "Error", "Select Record to void .");
				confirmPanel.setEnabled("Ok", true);
				return;
			}
			MRMA pay = new MRMA(Env.getCtx(), rma_ID, get_TrxName());

			try {
				FDialog.ask(m_WindowNo, form, "Void Confirmation",
						"Do you want to Void RMA- " + pay.getDocumentNo() + "?", new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {
									try {
										VoidRMA(rma_ID);
									} catch (Exception e) {
										// TODO: handle exception
									}
								}
							}
						});
			} catch (Exception e1) {
				// TODO: handle exception
			}
		} else if (m_attachmentList.contains(source)) {

			int loc = m_attachmentList.indexOf(source);
			int inv_ID = (Integer) allInvList.get(loc);

			Checkbox cb = (Checkbox) m_selectionList.get(loc);
			if (cb.isSelected() == false) {
				FDialog.error(m_WindowNo, form, "Error", "Select Record to void .");
				confirmPanel.setEnabled("Ok", true);
				return;
			}
			int AD_Table_ID = MInventory.Table_ID;
			int AD_Attachment_ID = 0;
			WAttachment viewAttach = new WAttachment(m_WindowNo, AD_Attachment_ID, AD_Table_ID, inv_ID, null);
			form.appendChild(viewAttach);
			LayoutUtils.openOverlappedWindow(form, viewAttach, "middle_center");
		}
		// end
		else if (e instanceof UploadEvent) {
			UploadEvent ue = (UploadEvent) e;
			processUploadMedia(ue.getMedia());

		}
		// end
		else if (source == bpgField) {

			ListItem listItembankAcc = bpgField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			C_BP_Group_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				C_BP_Group_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}
			m_C_BPartner_ID = 0;
			bpartnerSearch.setValue(null);
			Env.setContext(Env.getCtx(), form.getWindowNo(), "C_BP_Group_ID", C_BP_Group_ID);
			bpartnerSearch.actionRefresh();

			addInventory();

			allInvList = getAllInvList();
			for (int i = 0; i < allInvList.size(); i++) {
				int C_Payment_ID = (Integer) allInvList.get(i);
				addInvINFO(C_Payment_ID, i);
			}
			TotalField.setValue(df.format(totalAmt));
		} else if (source == regionListField) {

			ListItem listItemregion = regionListField.getSelectedItem();
			Object regionFieldvalue = null;
			KeyNamePair regionFieldvalueKeyNamePair = null;
			region_ID = 0;
			String vehicleName = "";

			if (listItemregion != null) {
				regionFieldvalueKeyNamePair = (KeyNamePair) listItemregion.getValue();
				regionFieldvalue = regionFieldvalueKeyNamePair.getKey();
				region_ID = Integer.valueOf(regionFieldvalue + "").intValue();

			}
			addInventory();

			allInvList = getAllInvList();
			for (int i = 0; i < allInvList.size(); i++) {
				int C_Payment_ID = (Integer) allInvList.get(i);
				addInvINFO(C_Payment_ID, i);
			}
			TotalField.setValue(df.format(totalAmt));
		}

		else if (source == createdQTo) {

			addInventory();

			allInvList = getAllInvList();
			for (int i = 0; i < allInvList.size(); i++) {
				int C_Payment_ID = (Integer) allInvList.get(i);
				addInvINFO(C_Payment_ID, i);
			}
			TotalField.setValue(df.format(totalAmt));
		} else if (source == createdQFrom) {

			addInventory();

			allInvList = getAllInvList();
			for (int i = 0; i < allInvList.size(); i++) {
				int C_Payment_ID = (Integer) allInvList.get(i);
				addInvINFO(C_Payment_ID, i);
			}
			TotalField.setValue(df.format(totalAmt));
		} else if (source instanceof Label) {
			for (int i = 0; i < allInvList.size(); i++) {

				int inv_ID = (Integer) allInvList.get(i);
				Label ordrLabel = (Label) invLabelList.get(i);

				if (source == ordrLabel) {
					if (!isSelectionSelected(m_selectionList.get(i))) {
						FDialog.error(m_WindowNo, form, "FillMandatory", " Document Not Selected ");
						return;
					}
					if (inv_ID > 0) {
						ArrayList lineMap = new ArrayList();
						if (hm.containsKey(inv_ID))
							lineMap = (ArrayList) hm.get(inv_ID);

						WReturnInfo ss = new WReturnInfo(m_WindowNo, inv_ID, lineMap, M_Locator_ID);
						ss.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

							@Override
							public void onEvent(Event event) throws Exception {

								/// if (ss.getList() != null && ss.getList().size() > 0)
								/// hm.put(inv_ID, ss.getList());

								System.out.println(hm);
								// ordrLabel.setStyle(: # );
								/// if (hm.containsKey(inv_ID))
								/// ordrLabel.setStyle( "cursor: pointer; text-decoration:
								/// underline;font-weight:bold;color: #229954 ");

								/*
								 * addInventory();
								 * 
								 * allInvList=getAllInvList(); for(int i=0;i<allInvList.size();i++){ int
								 * C_Payment_ID=(Integer)allInvList.get(i); addInvINFO(C_Payment_ID,i); }
								 * TotalField.setValue(df.format(totalAmt));
								 * 
								 */
							}
						});
					}
				}
			}
		} else if (source == instrumentField) {
			ListItem listItembankAcc = instrumentField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			ad_ref_List_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				ad_ref_List_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}
		} else if (source == bankField) {
			ListItem listItembankAcc = bankField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			C_bank_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				C_bank_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}

		}

		/*
		 * else if(source == instrumentField) { ListItem listItembankAcc =
		 * instrumentField.getSelectedItem(); Object bankAccFieldvalue =null;
		 * KeyNamePair bankAccFieldvalueKeyNamePair = null; tenderno=0;
		 * 
		 * if (listItembankAcc != null) { bankAccFieldvalueKeyNamePair =
		 * (KeyNamePair)listItembankAcc.getValue(); bankAccFieldvalue=
		 * bankAccFieldvalueKeyNamePair.getKey(); tenderno=Integer.valueOf(
		 * bankAccFieldvalue+"").intValue(); }
		 * 
		 * }
		 */
		else if (source == branchField) {

			/*
			 * ListItem listItembankAcc = branchField.getSelectedItem(); Object
			 * bankAccFieldvalue =null; KeyNamePair bankAccFieldvalueKeyNamePair = null;
			 * T_BankBranch_ID=0;
			 * 
			 * if (listItembankAcc != null) { bankAccFieldvalueKeyNamePair =
			 * (KeyNamePair)listItembankAcc.getValue(); bankAccFieldvalue=
			 * bankAccFieldvalueKeyNamePair.getKey(); T_BankBranch_ID=Integer.valueOf(
			 * bankAccFieldvalue+"").intValue(); }
			 */

		} else if (source == DocField) {

			/*
			 * ListItem listItemDoc = DocField.getSelectedItem(); Object DocFieldvalue
			 * =null; KeyNamePair DocFieldvalueKeyNamePair = null; C_DocType_ID=0;
			 * 
			 * if (listItemDoc != null) { DocFieldvalueKeyNamePair =
			 * (KeyNamePair)listItemDoc.getValue(); DocFieldvalue=
			 * DocFieldvalueKeyNamePair.getKey(); C_DocType_ID=Integer.valueOf(
			 * DocFieldvalue+"").intValue(); }
			 */

		} else if (source == billNoField) {
			invField.setFocus(true);
		}

		else if (source == invField) {

		}
		if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			// need to de-select the others in group

			//////////////////////////////// my enable okk
			enableOK();

		} // JCheckBox or JRadioButton

		if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			payment_isCheck();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		}

	}

	String contractNo = "";
	String docstatus = "";
	int c_bpartner_ID = 0;
	Date datestart = null;
	Date datefinish = null;
	int c_Order_ID = 0;
	String approved = "";

	// actionPerformed

	/**
	 * Enable/disable OK on selection
	 * 
	 */
	private void enableOK() {
		// Enable OK
		boolean OK = false;
		confirmPanel.setEnabled("Ok", true);
	}

	/**
	 * Enable/disable qty based on selection
	 * 
	 * @param source JCheckBox or JRadioButton
	 */

	private void payment_isCheck() {
		try {

			entryMap.clear();
			boolean isgross = false;
			int prevRMAType_ID = 0;
			boolean isselection = false;

			for (int i = 0; i < m_selectionList.size(); i++) {

				if (isSelectionSelected(m_selectionList.get(i))) {
					isselection = true;

					int inv_ID = (Integer) allInvList.get(i);
					MRMA mRma = new MRMA(Env.getCtx(), inv_ID, get_TrxName());

					if (hm.containsKey(inv_ID)) {
					} else {
						ArrayList billInv_List = getLine(inv_ID);
						hm.put(inv_ID, billInv_List);
					}
					// ==================================

					X_M_RMAType rmaType = new X_M_RMAType(Env.getCtx(), mRma.getM_RMAType_ID(), null);
					if (prevRMAType_ID <= 0) {
						prevRMAType_ID = mRma.getM_RMAType_ID();
					} else {
						if (mRma.getM_RMAType_ID() != prevRMAType_ID) {
							FDialog.error(m_WindowNo, form, "Error", "Please select same type of RMA");
							return;
						}
					}

					if (rmaType.getName().toLowerCase().contains("gross")) {
						isgross = true;
					}
				}
			}

			if (!isselection) {
				FDialog.error(m_WindowNo, form, "Error", "No record Selected.");
				return;
			}

			if (hm.size() <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "No record found.");
				return;

			}

			boolean isokay = rMAGross__isCheck();

			if (isokay) {

				try {
					FDialog.ask(m_WindowNo, form, "Save Confirmation",
							"Do you want to Confirm RMA?" + glob_msg + "<br>", new Callback<Boolean>() {

								@Override
								public void onCallback(Boolean result) {
									if (result) {
										try {
											payment_Save();
										} catch (Exception e) {
											// TODO: handle exception
										}
									}
								}
							});
				} catch (Exception e1) {
					// TODO: handle exception
				}
			}
		}

		catch (Exception e1) {
			e1.printStackTrace();
		}

	}

	int paymentId = 0;
	int print_ID = 0;

	private void payment_Save() {
		global_Info = "";
		boolean isselection = false;
		for (int i = 0; i < m_selectionList.size(); i++) {

			if (isSelectionSelected(m_selectionList.get(i))) {
				isselection = true;

				int inv_ID = (Integer) allInvList.get(i);
				MRMA mRma = new MRMA(Env.getCtx(), inv_ID, get_TrxName());
			}
		}

		if (!isselection) {
			FDialog.error(m_WindowNo, form, "Error", "No record Selected.");
			return;
		}

		if (hm.size() <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "No record found.");
			return;

		}

		try {

			int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
			MDocType doc = new MDocType(Env.getCtx(), C_DocType_ID, null);

			Boolean isCommit = true;
			info = "";
			//
			trx = null;
			trx = Trx.get(Trx.createTrxName(trxName), true);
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
			//
			String paymentDocNo_str_All = "";
			String paymentID_str_All = "";
			boolean isHeaderSave = false;
			MAllocationHdr alloc = null;

			if (trx.isActive()) {
				try {
					for (int i = 0; i < m_selectionList.size(); i++) {

						if (isSelectionSelected(m_selectionList.get(i))) {

							int rma_ID = (Integer) allInvList.get(i);
							MRMA mRma = new MRMA(Env.getCtx(), rma_ID, get_TrxName());

							if (hm.containsKey(rma_ID)) {

								X_M_RMAType rmaType = new X_M_RMAType(Env.getCtx(), mRma.getM_RMAType_ID(), null);
								if (rmaType.getName().toLowerCase().contains("gross")) {
									boolean issaved = gross_shipment_Save(get_TrxName(), rma_ID);
									if (issaved == false) {
										isCommit = false;
									}
								} else {
									boolean issaved = shipment_Save(get_TrxName(), rma_ID);
									if (issaved == false) {
										isCommit = false;
									}
								}
							}
						}
					}
					//
					if (isCommit != false) {
						trx.commit();
						info = info + " Document Saved Succesfully. ";
						FDialog.info(m_WindowNo, form, info + global_Info);
						clearAll();

					} else {
						FDialog.info(m_WindowNo, form, "Document not saved.Please try Again. <br>" + info);
						try {
							trx.rollback();
						} catch (Exception e1) {
						}
					}

				} catch (Exception ex) {
					isSave = false;
					try {
						trx.rollback();
					} catch (Exception e1) {
					}
					FDialog.info(m_WindowNo, form, "Document not saved.Please try Again.");
				}
				// isSave=true;
				finally {
					if (trx != null) {
						trx.close();
						trx = null;
					}
				}
			} else { // Transaction is not active
				FDialog.info(m_WindowNo, form, "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>");
			}
		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.info(m_WindowNo, form, "Document not saved.Please try Again.");
		} finally {
			if (trx != null) {
				trx.close();
				trx = null;
			}
		}
	}

	private void clearAll() {

		m_selectionList.clear();
		hm.clear();
		hm_bankAcct.clear();
		entryMap.clear();

		// allSelectField.setSelected(false);
		// m_C_BPartner_ID=0;
		addInventory();

		allInvList = getAllInvList();
		for (int i = 0; i < allInvList.size(); i++) {
			int C_Payment_ID = (Integer) allInvList.get(i);
			addInvINFO(C_Payment_ID, i);
		}
		TotalField.setValue(df.format(totalAmt));

		gross_productListMap.clear();

	}

	private void cmd_selection(Object source) {
		if (source == allSelectField) {
			for (int i = 0; i < m_selectionList.size(); i++) {
				Checkbox cb = (Checkbox) m_selectionList.get(i);
				cb.setSelected(isSelectionSelected(allSelectField));
				Button voidbtn = (Button) m_voidbtnList.get(i);
				voidbtn.setEnabled(isSelectionSelected(source));
				Button printbtn = (Button) m_printbtnList.get(i);
				printbtn.setEnabled(isSelectionSelected(source));
				Button attchbtn = (Button) m_attachmentList.get(i);
				attchbtn.setEnabled(isSelectionSelected(source));

				if (allSelectField.isSelected()) {
					int ninv_ID = (Integer) allInvList.get(i);
					MRMA newmRma = new MRMA(Env.getCtx(), ninv_ID, get_TrxName());

					for (int j = 0; j < m_selectionList.size(); j++) {
						if (isSelectionSelected(m_selectionList.get(j))) {
							int inv_ID = (Integer) allInvList.get(j);
							MRMA mRma = new MRMA(Env.getCtx(), inv_ID, get_TrxName());

							X_M_RMAType rmaType = new X_M_RMAType(Env.getCtx(), mRma.getM_RMAType_ID(), null);
							if (mRma.getM_RMAType_ID() != newmRma.getM_RMAType_ID()) {
								cb.setSelected(false);
								FDialog.error(m_WindowNo, form, "Error", "Please select same type of RMA");
								return;
							}
						}
					}
				}

			}
		} else {

		}

		if (m_selectionList.contains(source)) {

			// if(isSelectionSelected(source)) {
			int loc = m_selectionList.indexOf(source);
			Button voidbtn = (Button) m_voidbtnList.get(loc);
			voidbtn.setEnabled(isSelectionSelected(source));
			Button printbtn = (Button) m_printbtnList.get(loc);
			printbtn.setEnabled(isSelectionSelected(source));
			Button attchbtn = (Button) m_attachmentList.get(loc);
			attchbtn.setEnabled(isSelectionSelected(source));
			Checkbox cb = (Checkbox) m_selectionList.get(loc);

			int ninv_ID = (Integer) allInvList.get(loc);
			MRMA newmRma = new MRMA(Env.getCtx(), ninv_ID, get_TrxName());

			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					int inv_ID = (Integer) allInvList.get(i);
					MRMA mRma = new MRMA(Env.getCtx(), inv_ID, get_TrxName());

					X_M_RMAType rmaType = new X_M_RMAType(Env.getCtx(), mRma.getM_RMAType_ID(), null);
					if (mRma.getM_RMAType_ID() != newmRma.getM_RMAType_ID()) {
						cb.setSelected(false);
						FDialog.error(m_WindowNo, form, "Error", "Please select same type of RMA");
						return;
					}
				}
			}
			// }

		}

		/*
		 * for (int i = 0; i < m_selectionList.size(); i++) { Checkbox
		 * cb=(Checkbox)m_selectionList.get(i);
		 * cb.setSelected(isSelectionSelected(allSelectField)); }
		 */
	} // cmd_selection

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
	}

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 * 
	 */

	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();

		if (((String) name).equals("AD_Org_ID")) {
			if (value != "" && value!=null) {
				AD_Org_ID = Integer.parseInt(("" + value));

				addInventory();

				allInvList = getAllInvList();
				for (int i = 0; i < allInvList.size(); i++) {
					int C_Payment_ID = (Integer) allInvList.get(i);
					addInvINFO(C_Payment_ID, i);
				}
				TotalField.setValue(df.format(totalAmt));
			} else {
				AD_Org_ID = 0;
			}

		}

		else if (name.equals("C_BPartner_ID")) {
			if (value != null) {
				bpartnerField.setValue(value);
				C_BPartner_ID = ((Integer) value).intValue();
			} else {

				bpartnerField.setValue(value);
				C_BPartner_ID = 0;
			}
			addInventory();

			allInvList = getAllInvList();
			for (int i = 0; i < allInvList.size(); i++) {
				int C_Payment_ID = (Integer) allInvList.get(i);
				addInvINFO(C_Payment_ID, i);
			}
			TotalField.setValue(df.format(totalAmt));
		}

		else if (name.equals("C_Invoice_ID")) {

		} else if (name.equals("invPayAmtField")) {
			if (value != null) {
				invPayAmtField.setValue(value);
				invPayamt = (BigDecimal) value;

				if (invPayamt.compareTo(Env.ZERO) <= 0) {
					FDialog.error(m_WindowNo, "Amount can not be less than or equal to Zero.");
					return;
				}

				if (AD_Org_ID <= 0) {
					FDialog.error(m_WindowNo, "Please Select Organization.");
					return;
				}
			}
		} else if (name.equals("actualPayAmtField")) {

		} else if (name.equals("paidAmt")) {

		} else if (name.equals("writeOffAmt")) {

		}

	} // vetoableChange

	/**************************************************************************
	 * Lock User Interface. Called from the Worker before processing
	 * 
	 * @param pi process info
	 */
	public void lockUI() {
		Clients.showBusy("Processing...");
	} // lockUI

	/**
	 * Unlock User Interface. Called from the Worker when processing is done
	 * 
	 * @param pi result of execute ASync call
	 */
	public void unlockUI() {
		Clients.showBusy(null);
	} // unlockUI

	/**
	 * Check if the accounting period is opened/closed
	 * 
	 */
	private String isPeriodOpen(Timestamp DateTrx) throws Exception {
		String isPeriodOpen = "";
		// Timestamp DateTrx = (Timestamp)invDateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialDelivery)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}

	private boolean isIntegerValue(BigDecimal bd) {
		boolean ret;

		try {
			bd.toBigIntegerExact();
			ret = true;
		} catch (ArithmeticException ex) {
			ret = false;
		}
		return ret;
	}

	/*
	 * @date 17 June 09
	 */
	public int getStatusID() {
		return statusID;
	}

	/*
	 * @date 17 June 09
	 */
	public void setStatusID(int status_id) {
		statusID = status_id;
	}

	/**
	 * Set Trx
	 * 
	 * @param trxName transaction
	 */
	public void set_TrxName(String trxName) {
		m_trxName = trxName;
	} // setTrx

	/**
	 * Get Trx
	 * 
	 * @return transaction
	 */
	public String get_TrxName() {
		return m_trxName;
	} // getTrx

	public void setOrgID(int org_id) {
		orgID = org_id;
	}

	// ==for attachement
	private void processUploadMedia(Media media) {
		String fileName = media.getName();
		log.config(fileName);
		m_attachment = new MAttachment(Env.getCtx(), 335, 0, null);
		m_attachment.addEntry(fileName, getMediaData(media));
		bFile.setLabel(media.getName());
	}

	private byte[] getMediaData(Media media) {
		byte[] bytes = null;

		try {

			if (media.inMemory())
				bytes = media.isBinary() ? media.getByteData()
						: media.getStringData().getBytes(getCharset(media.getContentType()));
			else {
				InputStream is = media.getStreamData();
				ByteArrayOutputStream baos = new ByteArrayOutputStream();
				byte[] buf = new byte[1000];
				int byteread = 0;

				while ((byteread = is.read(buf)) != -1)
					baos.write(buf, 0, byteread);

				bytes = baos.toByteArray();
			}
		} catch (IOException e) {
			log.log(Level.SEVERE, e.getLocalizedMessage(), e);
			throw new IllegalStateException(e.getLocalizedMessage());
		}

		return bytes;
	}

	static private String getCharset(String contentType) {
		if (contentType != null) {
			int j = contentType.indexOf("charset=");
			if (j >= 0) {
				String cs = contentType.substring(j + 8).trim();
				if (cs.length() > 0)
					return cs;
			}
		}
		return "UTF-8";
	}

	private KeyNamePair[] getregion() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());

		String sql = "" + " Select C_SalesRegion_ID,name from " + " C_SalesRegion  "
				+ " WHERE isActive='Y' and AD_Client_ID=" + AD_Client_ID //+ " " + " and levelno = 4  "// AND AD_Org_ID =
																										// " +AD_Org_ID
				+ " order by name";
		return DB.getKeyNamePairs(sql, true);

	}

	private String getStringtender(String tendertype) {
		String tenderName = "";

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select ls.name " + " from AD_Ref_List ls "
				+ "join AD_Reference ref on(ref.AD_Reference_ID=ls.AD_Reference_ID) "
				+ "  where  ls.AD_Reference_ID=214 and ls.isactive ='Y' " + " and ls.value= '" + tendertype + "' ";

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			if (rs.next()) {

				tenderName = rs.getString(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return tenderName;
	}

	private String AreaCustomerQuery() {

		Timestamp now = new Timestamp(System.currentTimeMillis());
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		String text = dateFormat.format(now);
		// MUser user = new MUser(Env.getCtx(),loginUser_ID, null );
		// int c_bpartner_ID = user.getC_BPartner_ID();

		String sql = " (select customer_id From " + " "
				+ "(Select distinct cs.C_BPartner_ID as terrBP_ID,rg.name as terrName,rg.value as terrCode,bp.value||'-'||bp.name as terrOfficer,srgm.C_SalesRegion_Parent_ID,rg.C_SalesRegion_ID,bp.value as terrEmpID "
				+ " " + "from    C_SalesRegion rg "
				+ "	left join T_SupervisorAssignment cs on (rg.C_SalesRegion_ID=cs.C_SalesRegion_ID and cs.datestart = (Select max(datestart) from T_SupervisorAssignment where C_SalesRegion_ID=rg.C_SalesRegion_ID and datestart <= '"
				+ text + "' " + "	) and (cs.datefinish is null or cs.datefinish >= '" + text + "')) "
				+ "	left join C_BPartner bp on (bp.C_BPartner_ID=cs.C_BPartner_ID) "
				+ "	left join T_SalesRegionMapping srgm on (srgm.C_SalesRegion_ID=rg.C_SalesRegion_ID and srgm.datestart=(Select max(datestart) from T_SalesRegionMapping where C_SalesRegion_ID=rg.C_SalesRegion_ID and datestart <= '"
				+ text + "' " + "	)) "
				+ "	left join C_SalesRegion prg on (prg.C_SalesRegion_ID=srgm.C_SalesRegion_Parent_ID) "
				+ "	left join T_SalesRegionMapping srgm1 on (srgm1.C_SalesRegion_ID=prg.C_SalesRegion_ID and srgm1.datestart=(Select max(datestart) from T_SalesRegionMapping where C_SalesRegion_ID=prg.C_SalesRegion_ID and datestart <= '"
				+ text + "' " + "	)) " + " " + "where   rg.levelno=5 " + // and rg.AD_Org_ID="+AD_Org_ID+" " +
				" " + "order by terrName " + " " + ") tr " + " " + "left join " + " "
				+ "(Select distinct cs.C_BPartner_ID as areaBP_ID, rg.name as area,rg.value as areaCode,bp.value||'-'||bp.name as areaOff,srgm.C_SalesRegion_Parent_ID,rg.C_SalesRegion_ID,bp.value as areaEmpID "
				+ " " + "from    C_SalesRegion rg "
				+ "	left join T_SupervisorAssignment cs on (rg.C_SalesRegion_ID=cs.C_SalesRegion_ID and cs.datestart = (Select max(datestart) from T_SupervisorAssignment where C_SalesRegion_ID=rg.C_SalesRegion_ID and datestart <= '"
				+ text + "' " + "	) and (cs.datefinish is null or cs.datefinish >= '" + text + "')) "
				+ "	left join C_BPartner bp on (bp.C_BPartner_ID=cs.C_BPartner_ID) "
				+ "	left join T_SalesRegionMapping srgm on (srgm.C_SalesRegion_ID=rg.C_SalesRegion_ID and srgm.datestart=(Select max(datestart) from T_SalesRegionMapping where C_SalesRegion_ID=rg.C_SalesRegion_ID and datestart <= '"
				+ text + "' " + "	)) "
				+ "	left join C_SalesRegion prg on (prg.C_SalesRegion_ID=srgm.C_SalesRegion_Parent_ID) "
				+ "	left join T_SalesRegionMapping srgm1 on (srgm1.C_SalesRegion_ID=prg.C_SalesRegion_ID and srgm1.datestart=(Select max(datestart) from T_SalesRegionMapping where C_SalesRegion_ID=prg.C_SalesRegion_ID and datestart <= '"
				+ text + "' " + "	)) " + " " + "where   rg.levelno=4 " + // and rg.AD_Org_ID="+AD_Org_ID+" " +
				" " + "order by area " + " " + ")ar on (tr.C_SalesRegion_Parent_ID=ar.C_SalesRegion_ID) " + " "
				+ "left join  " + "( "
				+ "Select  territory_ID,bp.value as cus_val,bp.name as customer,cs.datefinish as enddate,bp.C_BPartner_ID as customer_id "
				+ " " + "from    T_CustomerAssignment cs  "
				+ "	join C_BPartner bp on (bp.C_BPartner_ID=cs.C_BPartner_ID) " + " " + "where    datestart <=  '"
				+ text + "' "
				+ "	 and cs.datestart = (Select max(datestart) from T_CustomerAssignment where C_Bpartner_ID=bp.c_bpartner_id and datestart <= '"
				+ text + "')	 " + "	and (cs.datefinish is null or cs.datefinish >= '" + text + "') " + " "
				+ "order by territory_ID " + ") customer on (customer.territory_ID = tr.C_SalesRegion_ID) " + " "
				+ " where ar.C_SalesRegion_ID in ( " + region_ID + ")" + " " + "  )";

		return sql;

	}

	private int getAPDocType() {
		C_DocType_ID = 0;

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_DocType_ID,name from C_DocType " + " where docbasetype in ('APP') and ad_client_id="
				+ AD_Client_ID // ARR
				+ " order by name ";

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			if (rs.next()) {

				C_DocType_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return C_DocType_ID;
	}

	private KeyNamePair[] getBPGroup() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());

		String sql = "" + " Select C_BP_Group_ID,name from " + " C_BP_Group  " + " WHERE isActive='Y' and AD_Client_ID="
				+ AD_Client_ID + " " + " order by name";
		return DB.getKeyNamePairs(sql, true);

	}

	private void printPayment(int C_Doctype_ID, int doc_ID, String documentno) {

		try {
			// printReport(doc_ID,"Money Receipt");
			printReport(doc_ID, "Receive/Inventory Voucher");

		} catch (Exception e1) {
			e1.printStackTrace();
		}

	}

	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;

	public boolean printReport(int M_Movement_ID, String reportname) {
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
		m_pi.setRecord_ID(M_Movement_ID);

		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo, "AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName(trxName), true);
		pp.startProcess(ctx, m_pi, trx1);
		trx1.commit();
		trx1.close();
		// System.out.println("test: ID: printed ");
		return true;
	} // init

	private void VoidRMA(int inv_ID) {

		try {

			boolean isCommit = true;
			// ===============================Save=============================
			// Savepoint sp1=null;

			boolean isProcessed = false;

			try {
				trx = null;
				trx = Trx.get(Trx.createTrxName("VoidRMA"), true);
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
					FDialog.info(m_WindowNo, form, info + "<br>" + "RMA Not Save");
					return;
				}
				if (trx.isActive()) {
					if (isCommit) {
						MRMA doc = new MRMA(Env.getCtx(), inv_ID, get_TrxName());
						boolean isprocessed = doc.processIt(MRMA.DOCACTION_Void);
						if (isprocessed) {
							if (!doc.save()) {

								isCommit = false;
								FDialog.error(m_WindowNo, form, "Message", " Record not voided" + doc.getProcessMsg());
								return;

							} else {

							}
						} else {
							isCommit = false;
							FDialog.error(m_WindowNo, form, "Message", " Record not voided" + doc.getProcessMsg());
							return;
						}

					}
					if (isCommit) {
						// trx.getConnection().commit();
						trx.commit();
						// FDialog.info(m_WindowNo, form, "Document Voided successfully.");
						// SessionManager.getAppDesktop().closeActiveWindow();
					} else {
						try {
							isCommit = false;
							// trx.getConnection().rollback(sp1);
							trx.rollback();
							System.out.println("Error");
							// isSave=false;
							FDialog.error(m_WindowNo, "Error", "Document not saved when voided." + info);
						} catch (Exception e1) {
							System.out.println("trx Rollback Excep" + e1.getMessage());
						}
					}

				}
			} // try
			catch (Exception e) {
//						/isMovementCreated=false;
				System.out.println(
						"Document void run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% " + e.getMessage());
				// isSave=false;
				System.out.println("Excep" + e.getMessage());
				try {
					// trx.getConnection().rollback(sp1);
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("trx Rollback Excep" + e1.getMessage());
				}
				System.out.println("Transaction has rollbacked");
				// No Production order created
				info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
			} finally {
				if (isCommit == false) {
					FDialog.error(m_WindowNo, "Error", "Request not Save.Please try again. <br> " + info);
				} else {

					FDialog.info(m_WindowNo, form, "Document Voided successfully.");
					addInventory();
					allInvList = getAllInvList();
					for (int i = 0; i < allInvList.size(); i++) {
						int Payment_ID = (Integer) allInvList.get(i);
						addInvINFO(Payment_ID, i);
					}
					TotalField.setValue(df.format(totalAmt));
				}
				if (trx != null)
					trx.close();
				trx = null;
			}
		} catch (Exception e1) {
			e1.printStackTrace();
		}

	}

	private void Reverse_Accrual(int C_Payment_ID) {

		try {

			boolean isCommit = true;
			// ===============================Save=============================
			// Savepoint sp1=null;

			boolean isProcessed = false;

			try {
				trx = null;
				trx = Trx.get(Trx.createTrxName("Reversepayment"), true);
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
					FDialog.info(m_WindowNo, form, info + "<br>" + "Inventory Not Save");
					return;
				}
				if (trx.isActive()) {
					if (isCommit) {
						MInventory Inventory = new MInventory(Env.getCtx(), C_Payment_ID, get_TrxName());

						boolean isprocessed = Inventory.processIt(MInventory.DOCACTION_Reverse_Accrual);
						if (isprocessed) {
							if (!Inventory.save()) {

								isCommit = false;
								FDialog.error(m_WindowNo, form, "Message", " Record not Reversed");
								return;

							}
						} else {
							isCommit = false;
							FDialog.error(m_WindowNo, form, "Message", " Record not Reversed");
							return;
						}

					}
					if (isCommit) {
						// trx.getConnection().commit();
						trx.commit();
						// FDialog.info(m_WindowNo, form, "Document Voided successfully.");
						// SessionManager.getAppDesktop().closeActiveWindow();
					} else {
						try {
							isCommit = false;
							// trx.getConnection().rollback(sp1);
							trx.rollback();
							System.out.println("Error");
							// isSave=false;
							FDialog.error(m_WindowNo, "Error", "Document not saved when Reversed." + info);
						} catch (Exception e1) {
							System.out.println("trx Rollback Excep" + e1.getMessage());
						}
					}

				}
			} // try
			catch (Exception e) {
//						/isMovementCreated=false;
				System.out.println(
						"Document void run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% " + e.getMessage());
				// isSave=false;
				System.out.println("Excep" + e.getMessage());
				try {
					// trx.getConnection().rollback(sp1);
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("trx Rollback Excep" + e1.getMessage());
				}
				System.out.println("Transaction has rollbacked");
				// No Production order created
				info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
			} finally {
				if (isCommit == false) {
					FDialog.error(m_WindowNo, "Error", "Request not Save.Please try again. <br> " + info);
				} else {

					FDialog.info(m_WindowNo, form, "Document Reversed successfully.");
					addInventory();
					allInvList = getAllInvList();
					for (int i = 0; i < allInvList.size(); i++) {
						int Payment_ID = (Integer) allInvList.get(i);
						addInvINFO(Payment_ID, i);
					}
					TotalField.setValue(df.format(totalAmt));
				}
				if (trx != null)
					trx.close();
				trx = null;
			}
		} catch (Exception e1) {
			e1.printStackTrace();
		}
	}

	private void Reverse_Correct(int C_Payment_ID) {

		try {

			boolean isCommit = true;
			// ===============================Save=============================
			// Savepoint sp1=null;

			boolean isProcessed = false;

			try {
				trx = null;
				trx = Trx.get(Trx.createTrxName("Reversepayment"), true);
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
					FDialog.info(m_WindowNo, form, info + "<br>" + "Inventory Not Save");
					return;
				}
				if (trx.isActive()) {
					if (isCommit) {
						MInventory Inventory = new MInventory(Env.getCtx(), C_Payment_ID, get_TrxName());

						boolean isprocessed = Inventory.processIt(MInventory.DOCACTION_Reverse_Correct);
						if (isprocessed) {
							if (!Inventory.save()) {

								isCommit = false;
								FDialog.error(m_WindowNo, form, "Message", " Record not Reversed");
								return;

							}
						} else {
							isCommit = false;
							FDialog.error(m_WindowNo, form, "Message", " Record not Reversed");
							return;
						}

					}
					if (isCommit) {
						// trx.getConnection().commit();
						trx.commit();
						// FDialog.info(m_WindowNo, form, "Document Voided successfully.");
						// SessionManager.getAppDesktop().closeActiveWindow();
					} else {
						try {
							isCommit = false;
							// trx.getConnection().rollback(sp1);
							trx.rollback();
							System.out.println("Error");
							// isSave=false;
							FDialog.error(m_WindowNo, "Error", "Document not saved when Reversed." + info);
						} catch (Exception e1) {
							System.out.println("trx Rollback Excep" + e1.getMessage());
						}
					}

				}
			} // try
			catch (Exception e) {
//						/isMovementCreated=false;
				System.out.println(
						"Document void run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% " + e.getMessage());
				// isSave=false;
				System.out.println("Excep" + e.getMessage());
				try {
					// trx.getConnection().rollback(sp1);
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("trx Rollback Excep" + e1.getMessage());
				}
				System.out.println("Transaction has rollbacked");
				// No Production order created
				info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
			} finally {
				if (isCommit == false) {
					FDialog.error(m_WindowNo, "Error", "Request not Save.Please try again. <br> " + info);
				} else {

					FDialog.info(m_WindowNo, form, "Document Reversed successfully.");
					addInventory();
					allInvList = getAllInvList();
					for (int i = 0; i < allInvList.size(); i++) {
						int Payment_ID = (Integer) allInvList.get(i);
						addInvINFO(Payment_ID, i);
					}
					TotalField.setValue(df.format(totalAmt));
				}
				if (trx != null)
					trx.close();
				trx = null;
			}
		} catch (Exception e1) {
			e1.printStackTrace();
		}
	}

	private ArrayList getOrderLine(int M_Inventory_ID) {
		ArrayList data1 = new ArrayList();

		String sql = "Select m_inventoryline_ID from m_inventoryline where M_Inventory_ID= " + M_Inventory_ID
				+ " and isActive='Y' "
				// + "and M_Product_ID > 0 "
				+ "order by line";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				data1.add(rs.getInt(1));
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return data1;
	}

	private BigDecimal getavailableQty(int m_pro_ID, int locator_ID) {

		StringBuffer sql = new StringBuffer("");

		BigDecimal qty = Env.ZERO;

		sql.append("SELECT coalesce(sum(s.qtyonhand) ,0) AS QtyAvailable " + "FROM M_StorageOnHand s "
				+ " WHERE s.M_Product_ID =" + m_pro_ID + " AND s.m_locator_id= " + locator_ID + "");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(1) != null)
					qty = rs.getBigDecimal(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return qty;

	}

	private ArrayList getLine(int rec_ID) {
		ArrayList data1 = new ArrayList();

		String sql = "Select m_rmaLine_ID,qty, description from m_rmaLine where M_RMA_ID= " + rec_ID
				+ " and isActive='Y' "
				// + "and M_Product_ID > 0 "
				+ "order by line";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				WNumberEditor toBeShippedQty = new WNumberEditor("toBeShippedQty", false, false, true,
						DisplayType.Quantity, "");
				toBeShippedQty.setValue(rs.getBigDecimal(2));
				toBeShippedQty.addValueChangeListener(this);
				line.add(rs.getInt(1));
				line.add(toBeShippedQty);
				line.add(rs.getString(3));
				data1.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return data1;
	}

	HashMap entryMap = new HashMap();
	boolean isEntered = false;
	HashMap gross_productListMap = new HashMap();
	HashMap charge_discount_listMap = new HashMap();

	String glob_msg = "";

	private boolean rMAGross__isCheck() {

		glob_msg = "";
		boolean iscommit = true;
		try {

			int C_DocType_ID = getDocType_ID("AR Credit Memo");// 1000004;
			if (C_DocType_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "'AR Credit Memo' Document Type not found.");
				isEntered = false;// 29 July 09
				iscommit = false;
				return iscommit;
			}

			C_DocType_ID = getDocType_ID("AP CreditMemo");// 1000006;
			if (C_DocType_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "'AP CreditMemo' Document Type not found.");
				isEntered = false;// 29 July 09
				iscommit = false;
				return iscommit;
			}

			gross_productListMap.clear();

			for (int i = 0; i < m_selectionList.size(); i++) {

				if (isSelectionSelected(m_selectionList.get(i))) {

					int inv_ID = (Integer) allInvList.get(i);
					MRMA mRma = new MRMA(Env.getCtx(), inv_ID, get_TrxName());

					Timestamp DateTrx = null;
					if (mRma.get_Value("ReturnDate") != null) {
						DateTrx = (Timestamp) mRma.get_Value("ReturnDate");
					}
					String isPeriodOpen = isPeriodOpenAcct(DateTrx);
					if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
						isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
						FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
						isEntered = false;
						iscommit = false;
						return iscommit;
					}
					Timestamp dateOrdered = DateTrx;

					ArrayList billInv_List = new ArrayList();
					if (hm.containsKey(inv_ID)) {
						billInv_List = (ArrayList) hm.get(inv_ID);
					}
					// ==================================

					if (billInv_List.size() > 0) {

						String givenMovementList_msg = "<b><font size=1></font></b>";
						givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>"
								+ "<tr BGCOLOR='#C0C0C0'>" + "<td><font size=1>Product</font></td>";
						givenMovementList_msg = givenMovementList_msg + "<td><font size=1>Return Qty</font></td>"
								+ "</tr>";

						m_C_BPartner_ID = mRma.getC_BPartner_ID();

						MBPartner mBPartner = null;
						if (m_C_BPartner_ID != 0) {
							mBPartner = new MBPartner(ctx, m_C_BPartner_ID, null);
						}
						if (mBPartner == null) {
							FDialog.error(m_WindowNo, form, "FillMandatory", "select Bussness Parner.");
							isEntered = false;// 29 July 09
							iscommit = false;
							return iscommit;
						}
						int AD_User_ID = mRma.getSalesRep_ID();

						if (AD_User_ID == 0) {
							FDialog.error(m_WindowNo, form, "FillMandatory", "select Sales Rep.");
							isEntered = false;// 29 July 09
							iscommit = false;
							return iscommit;
						}
						ArrayList gross_productList = new ArrayList();
						ArrayList product_discounts = new ArrayList();
						HashMap prod_discounts = new HashMap();
						ArrayList product_discount_list = new ArrayList();
						ArrayList product_discount_list_schema = new ArrayList();
						BigDecimal totalDiscount = Env.ZERO;

						product_discounts.clear();
						prod_discounts.clear();
						product_discount_list.clear();
						product_discount_list_schema.clear();

						String orderLineID = "";
						String discountProductID = "";
						String discountChargeID = "";
						String discount_type = "";

						int RM_DiscountSchema_ID = 0;
						MBPartner bp_parter = null;
						String cash_credit_disc = "N";
						String discount_category = "";
						for (int j = 0; j < billInv_List.size(); j++) {

							Vector line = (Vector) billInv_List.get(j);

							// int M_Product_ID = ((Integer)line.get(0));
							int rmaLine_ID = ((Integer) line.get(0));
							MRMALine rln = new MRMALine(Env.getCtx(), rmaLine_ID, null);
							MProduct product1 = new MProduct(Env.getCtx(), rln.getM_Product_ID(), null);
							int M_Product_ID = rln.getM_Product_ID();
							WNumberEditor returnQtyfield = (WNumberEditor) line.get(1);

							BigDecimal salesQty = Env.ZERO;

							try {
								salesQty = (BigDecimal) returnQtyfield.getValue();
							} catch (Exception e111) {
								System.out.println("Exception:" + e111.getMessage());
								String msg = "Give correct Entry for <font color=blue> " + product1.getValue() + " - "
										+ product1.getName() + "</font>";
								FDialog.error(m_WindowNo, form, "Error", msg);
								iscommit = false;
								return iscommit;
							}

							if (salesQty.compareTo(Env.ZERO) <= 0) {
								String msg = "Return Qty must be greater than Zero for <br> <font color=blue>"
										+ product1.getValue() + " - " + product1.getName() + "</font>";
								FDialog.error(m_WindowNo, form, "Error", msg);
								iscommit = false;
								return iscommit;
							}
							gross_productList.add(M_Product_ID);

							givenMovementList_msg = givenMovementList_msg + "" + "<tr>"
									+ "<td BGCOLOR='#87AFC7'><font size=-2>" + product1.getValue() + " - "
									+ product1.getName() + "</font></td>";
							givenMovementList_msg = givenMovementList_msg + "<td BGCOLOR='#66FFCC'><font size=-2>"
									+ salesQty + "</font></td>" + "</tr>";

							// ===============================Discount Calculation=======================

							BigDecimal qty = salesQty;

							bp_parter = MBPartner.get(Env.getCtx(), m_C_BPartner_ID);
							int C_BP_Group_ID = bp_parter.getC_BP_Group_ID();
							int C_BPartner_Location_ID = 0;
							int M_Warehouse_ID = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");

							if (bp_parter.getSO_CreditLimit().compareTo(Env.ZERO) > 0) {
								cash_credit_disc = "credit_discount='Y'";
							} else {
								cash_credit_disc = "cash_discount='Y'";
							}

							Vector v = new Vector();

							ArrayList soDiscounts = new ArrayList();
							Vector soDiscount_v = new Vector();
							BigDecimal discountPrice = null;
							BigDecimal orderedQty = null;
							BigDecimal discountQty = null;
							BigDecimal actualPrice = null;
							BigDecimal totalDiscountAmt = Env.ZERO; // =============18-07-2018 null;
							boolean isproductBase = false;
							try {

							} catch (Exception ex) {
								System.out.println(ex.getMessage());
							}

							for (int s = 0; s < soDiscounts.size(); s++) {

							}

							// ===================End Discount Calculation==========================
						}
						gross_productListMap.put(inv_ID, gross_productList);

						givenMovementList_msg = givenMovementList_msg + "</table>";
						givenMovementList_msg = givenMovementList_msg + "<table> </br>";

						glob_msg = glob_msg + "<br>" + givenMovementList_msg;
					}

				}

			}

		} catch (Exception e1) {
			e1.printStackTrace();
		}

		return iscommit;

	}

	/**
	 * Check if the accounting period is opened/closed
	 * 
	 */
	private String isPeriodOpenAcct(Timestamp DateTrx) throws Exception {
		String isPeriodOpen = "";
		// Timestamp DateTrx = (Timestamp)dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_ARCreditMemo)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}

	String global_Info = "";

	private boolean gross_shipment_Save(String trxName, int rma_ID) {

		boolean isCommit = true;
		// int p_M_InOut_ID=0;

		try {
			// get dated timestamp
			MRMA rma = new MRMA(Env.getCtx(), rma_ID, trxName);
			Timestamp DateTrx = null;
			if (rma.get_Value("ReturnDate") != null) {
				DateTrx = (Timestamp) rma.get_Value("ReturnDate");
			}
			int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
			// Organization
			Object orgFieldvalue = null;
			orgFieldvalue = orgField.getValue();
			int AD_Org_ID = Integer.valueOf(orgFieldvalue + "").intValue();

			m_C_BPartner_ID = rma.getC_BPartner_ID();

			MBPartner mBPartner = null;
			if (m_C_BPartner_ID != 0) {
				mBPartner = new MBPartner(ctx, m_C_BPartner_ID, null);
			}
			int priceList_ID = 0;

			int M_Warehouse_ID = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");

			boolean isSalesOrderCreated = false;
			BigDecimal TotalQty = Env.ZERO;
			BigDecimal TotalSalesQty = Env.ZERO;

			String productName = "";
			MProduct product1 = null;

			int minoutId = 0;
			Savepoint sp1 = null;
			try {
				String MovementType = "C+";
				int DocType_ID = getDocType_ID("MM Customer Return");

				boolean isAtLeastOneSelected = false;
				String description = "";
				MOrder mOrder = null;
				MInOutExt mInout = null;
				String mInoutDocNo_str = "";
				BigDecimal grandTotal = Env.ZERO;

				String m_attributesetInsFromId_str = "";
				int M_AttributeSetInstance_ID = 0;
				String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name");
				BigDecimal salesQty = Env.ZERO;
				/*
				 * int AD_User_ID = Env.getContextAsInt(Env.getCtx(), "#AD_User_ID");
				 * if(AD_User_ID==0) AD_User_ID=1000001;
				 */

				ArrayList gross_productList = (ArrayList) gross_productListMap.get(rma_ID);

				// boolean IsSOTrx=false;
				if (gross_productList != null) {
					mInout = new MInOutExt(Env.getCtx(), 0, trxName);
					if (description != null && (description.equals("null") || description.equals(""))) {
						description = description + "";
					} else {
						description = description + "\n";
					}
					mInout.setIsSOTrx(true);
					mInout.setDescription(description);
					mInout.setBPartner(mBPartner);
					mInout.setDocAction(mInout.DOCACTION_Complete);
					mInout.setIsApproved(true);
					mInout.setDeliveryRule(mInout.DELIVERYRULE_Availability);
					mInout.setM_RMA_ID(rma_ID); // rmaIdGlobal);
					mInout.setSendEMail(false);

					mInout.setAD_Org_ID(AD_Org_ID);
					mInout.setM_Warehouse_ID(M_Warehouse_ID);
					mInout.setDateAcct(DateTrx);
					mInout.setMovementDate(DateTrx);
					mInout.setMovementType(MovementType);
					mInout.setC_DocType_ID(DocType_ID); // =====MM Customer Return // 1000015
					mInout.setDeliveryRule("A");
					mInout.setDeliveryViaRule("P");
					mInout.setFreightCostRule("I");
					mInout.setIsInDispute(false);
					mInout.setIsInTransit(false);
					mInout.setIsPrinted(false);
					mInout.setPriorityRule("5");
					mInout.setProcessed(false);
					mInout.setSalesRep_ID(rma.getSalesRep_ID());

					boolean isSaveSO = mInout.save();
					minoutId = mInout.get_ID();

					if (!isSaveSO) {
						System.out.println("Shipment not saved");
						info = info + "Sales Order not saved";
						isCommit = false;
					} else {
						isSalesOrderCreated = true;
						minoutId = mInout.get_ID();
						p_M_InOut_ID = mInout.get_ID();
						mInoutDocNo_str = mInout.getDocumentNo();
						global_Info = global_Info + "\n Receive Doc No : " + mInoutDocNo_str + "\n";
						findRma(trxName, rma_ID);
					}
				}
				System.out.println("mSalesOrderId::" + minoutId);
				int LineNo = 10;
				int createdLine = 0;
				BigDecimal lineNetAmt = Env.ZERO;

				for (int i = 0; i < rma_productList.size() && isCommit != false; i++) {
					{

						Vector rmalineProductLine = (Vector) rma_productList.get(i);
						// MInOutLine premInoutLine=null;
						MInOutLineExt mInoutLine = null;
						boolean isSave_mInoutLineLine = false;

						/*
						 * String aaa= String.valueOf(rmalineProductLine.get(0)); int inout_ID=
						 * (Integer.parseInt(aaa)); premInoutLine=new MInOutLine(Env.getCtx(), inout_ID,
						 * trxName); M_Locator_ID=premInoutLine.getM_Locator_ID();
						 */
						MInOutLine mInoutLine1 = new MInOutLine(mInout);
						mInoutLine = new MInOutLineExt(Env.getCtx(), mInoutLine1.get_ID(), trxName);
						String aaa = String.valueOf(rmalineProductLine.get(1));
						int rmaline_ID = (Integer.parseInt(aaa));
						mInoutLine.setM_RMALine_ID(rmaline_ID);

						MRMALine rml = new MRMALine(Env.getCtx(), rmaline_ID, trxName);

						mInoutLine.setAD_Org_ID(AD_Org_ID);

						mInoutLine.setM_Product_ID(rml.getM_Product_ID());
						MProduct mp = new MProduct(Env.getCtx(), rml.getM_Product_ID(), trxName);
						mInoutLine.setC_UOM_ID(mp.getC_UOM_ID());
						mInoutLine.setM_AttributeSetInstance_ID(rml.getM_AttributeSetInstance_ID());
						BigDecimal salesQty1 = Env.ZERO;
						aaa = String.valueOf(rmalineProductLine.get(2));
						salesQty1 = new BigDecimal((String) aaa);
						mInoutLine.setQtyEntered(salesQty1);
						mInoutLine.setMovementQty(salesQty1);
						mInoutLine.setLine(LineNo);
						mInoutLine.setIsInvoiced(false);
						mInoutLine.setIsDescription(false);
						mInoutLine.setM_Locator_ID(M_Locator_ID);
						mInoutLine.setProcessed(false);
						/// shyamal
						mInoutLine.setC_Activity_ID(rml.getM_InOutLine().getC_Activity_ID());
						mInoutLine.setC_Activity_ID(rml.getM_InOutLine().getUser1_ID());
						mInoutLine.setC_Activity_ID(rml.getM_InOutLine().getUser2_ID());
						mInoutLine.setC_Activity_ID(rml.getM_InOutLine().getC_OrderLine().getC_Tax_ID());
						///
						isSave_mInoutLineLine = mInoutLine.save();
						if (!isSave_mInoutLineLine) {
							isCommit = false;
							System.out.println("SO Line not saved yyy");
							info = info + "\n<font color=red size=3>Error : Shipment :" + mInoutDocNo_str
									+ "(Line Not Saved) Not Completed.\n" + "" + "The reason May be:"
									+ Msg.translate(ctx, mInout.getProcessMsg()) + "\n Please Contact System Admin\n";
						} else {
							LineNo += 10;
							createdLine += 1;
						}
					}
				}

				// start processes
				System.out.println("mSalesOrderId:" + minoutId);
				boolean isUpdateSO = false;

				if (minoutId > 0 && isCommit != false) {
					// m_C_Order_ID=minoutId;

					if (!info.contains("Error")) {
						mInout.setDocAction(mInout.DOCACTION_Complete);
						boolean isProcessed = false;
						isProcessed = mInout.processIt(mInout.DOCACTION_Complete);
						// all process
						if (!isProcessed) {
							isCommit = false;
							System.out.println("Shipment Order not Updated.");
							info = info + "\n<font color=red size=3>Error : Shipment :" + mInoutDocNo_str
									+ " Not Saved & Not Completed.\n" + "" + "The reason May be:"
									+ Msg.translate(ctx, mInout.getProcessMsg()) + "\n Please Contact System Admin\n";
						} else {
							String mess = "";
							// mess= (String)descriptn.getValue();
							/// setDescription(mess);
							mInout.setDescription(rma.getDescription()); // mess

							isUpdateSO = mInout.save();
							if (!isUpdateSO) {
								isCommit = false;
								System.out.println("Sales Order not Updated.");
								info = info + "\n<font color=red size=3>Error : SalesOrder :" + mInoutDocNo_str
										+ " Not Saved & Not Completed.\n" + "" + "The reason May be:"
										+ Msg.translate(ctx, mInout.getProcessMsg())
										+ "\n Please Contact System Admin\n";
							}
						}
					} else {
						System.out.println("Error");
						isSave = false;
						isCommit = false;
					}
				}
				System.out.println("minoutId process  end\n\n\n\n\n\n======================================");
				// trx.getConnection().commit();

				if (p_M_InOut_ID != 0 && isCommit != false) {
					boolean isaved = gross_createInvoice(trxName, rma_ID);
					p_M_InOut_ID = 0;

					if (isaved == false) {
						isSave = false;
						isCommit = false;
					}
				}
			} catch (Exception ex) {
				isSave = false;
				isCommit = false;
			}
		} catch (Exception e1) {
			e1.printStackTrace();
			isCommit = false;
		}
		return isCommit;
	}

	private KeyNamePair[] getRMAType() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select M_RMAType_ID,name from M_RMAType  where (name) like 'Vendor RMA' "
				+ " and ad_client_id=" + AD_Client_ID + " order by name ";

		return DB.getKeyNamePairs(sql, true);
	}

	int p_M_PriceList_ID = 0;

	private void getPriceLists() {

		p_M_PriceList_ID = 0;

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
		sql.append(
				"select * from  M_PriceList where isSoPricelist='Y' and isActive='Y' and ad_client_id=" + AD_Client_ID);

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				p_M_PriceList_ID = rs.getInt(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}

	private MDiscountSchemaBreak[] m_breaks = null;

	public MDiscountSchemaBreak[] getBreaks(int M_DiscountSchema_ID) {
		if (m_breaks != null)
			return m_breaks;

		String sql = "SELECT * FROM M_DiscountSchemaBreak WHERE M_DiscountSchema_ID=? ORDER BY SeqNo";
		ArrayList<MDiscountSchemaBreak> list = new ArrayList<MDiscountSchemaBreak>();
		PreparedStatement pstmt = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			pstmt.setInt(1, M_DiscountSchema_ID);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
				list.add(new MDiscountSchemaBreak(Env.getCtx(), rs, null));
			rs.close();
			pstmt.close();
			pstmt = null;
		} catch (Exception e) {
			log.log(Level.SEVERE, sql, e);
		}
		try {
			if (pstmt != null)
				pstmt.close();
			pstmt = null;
		} catch (Exception e) {
			pstmt = null;
		}
		m_breaks = new MDiscountSchemaBreak[list.size()];
		list.toArray(m_breaks);
		return m_breaks;
	}

	public MDiscountSchemaBreak[] getBreaksForRangeDiscount(int M_DiscountSchema_ID) {
		m_breaks = null;

		String sql = "SELECT * FROM M_DiscountSchemaBreak WHERE M_DiscountSchema_ID=? ORDER BY SeqNo";
		ArrayList<MDiscountSchemaBreak> list = new ArrayList<MDiscountSchemaBreak>();
		PreparedStatement pstmt = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			pstmt.setInt(1, M_DiscountSchema_ID);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
				list.add(new MDiscountSchemaBreak(Env.getCtx(), rs, null));
			rs.close();
			pstmt.close();
			pstmt = null;
		} catch (Exception e) {
			log.log(Level.SEVERE, sql, e);
		}
		try {
			if (pstmt != null)
				pstmt.close();
			pstmt = null;
		} catch (Exception e) {
			pstmt = null;
		}
		m_breaks = new MDiscountSchemaBreak[list.size()];
		list.toArray(m_breaks);
		return m_breaks;
	}

	private int getDocType_ID(String docname) {

		int docType_ID = 0;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql.append("SELECT C_DocType_ID FROM C_DocType WHERE AD_Client_ID=" + AD_Client_ID + " and name like '"
				+ docname + "' and isActive='Y' ");

		log.fine("InvSQL=" + sql.toString());

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				docType_ID = rs.getInt(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		return docType_ID;
	}

	ArrayList rma_productList = new ArrayList();

	private void findRma(String trxName, int rec_ID) {
		rma_productList.clear();
		rma_productList = getProductFroRma(trxName, rec_ID);
	}

	public ArrayList getProductFroRma(String trxName, int rec_ID) {
		ArrayList data = new ArrayList();

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
		sql.append("SELECT rml.M_INOUTLINE_ID,rml.M_RMAline_ID,qty from M_RMAline rml " + "where M_RMA_ID=" + rec_ID);

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), trxName);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();

				line.add(rs.getInt(1));
				line.add(rs.getInt(2));
				line.add(rs.getBigDecimal(3));
				data.add(line);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return data;
	}

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getLocators(String wareHouseId) {
		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator  "
				+ "WHERE  lower(value) not like '%replacement%' and isActive='Y' and M_Warehouse_ID=" + wareHouseId
				+ " ORDER BY Value";
		; // 17 June 09

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	int p_M_InOut_ID = 0;

	private boolean gross_createInvoice(String trxName, int rma_ID) {

		boolean isCommit = true;
		// Timestamp DateTrx = (Timestamp)dateField.getValue();
		int tax_select_id = getTax();

		getPriceLists();
		if (p_M_InOut_ID == 0)
			throw new IllegalArgumentException("No Shipment");
		MInOut ship = new MInOut(Env.getCtx(), p_M_InOut_ID, trxName);
		Timestamp DateTrx = ship.getDateAcct();
		if (ship.get_ID() == 0)
			throw new IllegalArgumentException("Shipment not found");
		if (!MInOut.DOCSTATUS_Completed.equals(ship.getDocStatus()))
			throw new IllegalArgumentException("Shipment not completed");

		MInvoiceExt invoice = new MInvoiceExt(ship, null);
		invoice.setDocStatus(invoice.DOCSTATUS_Drafted);
		invoice.setDocAction(invoice.DOCACTION_Complete);
		invoice.setDateInvoiced(DateTrx);
		invoice.setDateAcct(DateTrx);

		int C_DocType_ID = 0;
		C_DocType_ID = getDocType_ID("AR Credit Memo"); // 1000004;

		invoice.setC_DocType_ID(C_DocType_ID);
		invoice.setC_DocTypeTarget_ID(C_DocType_ID);

		int aa = ship.getM_RMA_ID();
		if (p_M_PriceList_ID != 0 && ship.getM_RMA_ID() != 0)
			invoice.setM_PriceList_ID(p_M_PriceList_ID);

		if (!invoice.save()) {
			info = info + " Can not save Invoice";

		}
		MInOutLine[] shipLines = ship.getLines(false);
		for (int i = 0; i < shipLines.length; i++) {
			MInOutLine sLine1 = shipLines[i];
			MInOutLineExt sLine = new MInOutLineExt(Env.getCtx(), sLine1.get_ID(), get_TrxName());
			if (sLine.getM_RMALine_ID() > 0) {
				BigDecimal bonusQty = Env.ZERO;

				/*
				 * ArrayList product_discount_list =
				 * (ArrayList)product_discount_listMap.get(rma_ID);
				 * 
				 * for (int j = 0; j < product_discount_list.size() && isCommit!=false; j++) {
				 * Vector shipmentlineProductLine=(Vector)product_discount_list.get(j);
				 * 
				 * BigDecimal salesQty1 =Env.ZERO; int
				 * m_prod_ID=(Integer)shipmentlineProductLine.get(0); if(sLine.getM_Product_ID()
				 * == m_prod_ID) bonusQty = (BigDecimal)shipmentlineProductLine.get(1); }
				 */
				BigDecimal invQty = sLine.getMovementQty().subtract(bonusQty);
				if (invQty.compareTo(Env.ZERO) <= 0) {
					continue;
				}
				MInvoiceLineExt line = new MInvoiceLineExt(invoice);
				line.setShipLine(sLine);
				// line.setC_Tax_ID(tax_select_id);
				/// line.setC_Tax_ID(getTaxIDFromProduct(sLine.getM_Product_ID(),
				// sLine.getAD_Org_ID()));//by ayesha

				if (sLine.sameOrderLineUOM())
					line.setQtyEntered(invQty);
				else
					line.setQtyEntered(invQty);
				line.setQtyInvoiced(invQty);
				MRMALine rml = new MRMALine(Env.getCtx(), sLine.getM_RMALine_ID(), trxName);
				/// shyamal
				line.setC_Activity_ID(rml.getM_InOutLine().getC_Activity_ID());
				line.setC_Activity_ID(rml.getM_InOutLine().getUser1_ID());
				line.setC_Activity_ID(rml.getM_InOutLine().getUser2_ID());
				line.setC_Activity_ID(rml.getM_InOutLine().getC_OrderLine().getC_Tax_ID());
				///
				line.setPrice(rml.getAmt());
				if (!line.save()) {
					info = info + " Can not save Invoice";
					isCommit = false;
				}
			}
		}

		/*
		 * //======================Newly Added======================= int
		 * LineNo=9000000; ArrayList product_discount_list_schema =
		 * (ArrayList)product_discount_list_schemaMap.get(rma_ID); for (int i = 0; i <
		 * product_discount_list_schema.size() && isCommit!=false; i++) { Vector
		 * shipmentlineProductLine=(Vector)product_discount_list_schema.get(i);
		 * 
		 * BigDecimal salesQty1 =Env.ZERO; int
		 * m_prod_ID=(Integer)shipmentlineProductLine.get(0); salesQty1 =
		 * (BigDecimal)shipmentlineProductLine.get(1); int
		 * m_discountSchema_ID=(Integer)shipmentlineProductLine.get(2);
		 * 
		 * MInvoiceLine line = new MInvoiceLine(invoice);
		 * 
		 * line.setM_Product_ID(m_prod_ID); MProduct mp =new
		 * MProduct(Env.getCtx(),m_prod_ID,trxName); line.setC_UOM_ID(mp.getC_UOM_ID());
		 * line.setM_AttributeSetInstance_ID(0); line.setPrice(Env.ZERO);
		 * line.setQty(salesQty1); line.setLine(LineNo);
		 * line.setPriceList(getPrice(m_prod_ID,invoice.getM_PriceList_ID()));
		 * line.setDescription("DiscountSchema_ID : "+m_discountSchema_ID);
		 * line.setC_Tax_ID(getTaxIDFromProduct(m_prod_ID, invoice.getAD_Org_ID()));//by
		 * ayesha
		 * 
		 * if(!line.save()) { isCommit=false; info=
		 * info+"\n<font color=red size=3>Error : Invoice Line for discount Prod not Saved.\n"
		 * +""; } else { LineNo +=10; } }
		 */
		// ======================Newly Added=======================

		String inv = invoice.getDocumentNo();
		invoice.setDocAction(invoice.DOCACTION_Complete);

		boolean isProcessed = false;
		try {

			isProcessed = invoice.processIt(invoice.DOCACTION_Complete);
			if (isProcessed) {
				invoice.setDocStatus("CO");
				invoice.save();
				global_Info = global_Info + "\n Invoice Doc No : " + invoice.getDocumentNo() + "\n";
			} else {
				isCommit = false;
				info = info + " Can not save Invoice";

			}
		} catch (Exception ex) {
			isSave = false;
			isCommit = false;

		}
		return isCommit;
	}

	private int getTax() {
		int tax_select_ID = 0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		Boolean firstTaxID = true;
		String sql = "";
		try {
			sql = ("select C_Tax_ID,name,rate from  C_Tax"
					+ " where  issalestax='Y' AND isDefault='Y' AND AD_Client_ID=" + AD_Client_ID
					+ " AND isActive='Y' AND AD_Org_ID = " + AD_Org_ID + " order by C_Tax_ID");
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				tax_select_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return tax_select_ID;
	}

	private BigDecimal getPrice(int prod_id, int M_PriceList_ID) {

		BigDecimal price = Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
		sql.append(
				"select p.M_Product_ID,p.Value as pValue,mp.pricestd as pricelist,mp.pricelimit as pricelimit from M_ProductPrice mp "
						+ " INNER JOIN M_Product p ON (p.M_Product_ID=mp.M_Product_ID)  where"
						+ " M_PriceList_Version_ID= (SELECT max(M_PriceList_Version_ID) from M_PriceList_Version where isActive='Y' and M_PriceList_ID="
						+ M_PriceList_ID + ")" + " AND mp.IsActive='Y' AND p.M_Product_ID =" + prod_id);
		;

		log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				price = rs.getBigDecimal(3);
			}

			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		return price;
	}

	private int getTaxIDFromProduct(int pid, int AD_Org_ID) {

		PreparedStatement pstmt = null;
		ResultSet rs = null;

		int tax_ID = 0;
		String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		// int AD_Org_ID= getAD_Org_ID();
		{
			String sql = "";
			try {

				sql = ("select coalesce(tax.C_Tax_ID,0),tax.name,tax.rate " + " from  C_Tax tax"
						+ " join m_product mp on(tax.C_TaxCategory_ID= mp.C_TaxCategory_ID )"
						+ " where  tax.issalestax='Y' " + " AND tax.AD_Client_ID=" + AD_Client_ID
						+ " AND tax.isActive='Y' AND tax.AD_Org_ID = " + AD_Org_ID + " and mp.m_product_ID = " + pid
						+ " order by tax.C_Tax_ID");
//				//System.out.println("sql"+sql);
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()) {
					tax_ID = rs.getInt(1);

				}
				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}

		return tax_ID;
	}

	ArrayList selectedProdList = new ArrayList();
	HashMap selectedProdList_map = new HashMap();

	public BigDecimal getAlreadyReturnedQty(int inoutLine_id) {

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		BigDecimal returnedQty = Env.ZERO;

		sql = new StringBuffer("");
		sql.append(" SELECT SUM(Qty) FROM M_RMALine rl " + " JOIN M_RMA r ON (r.M_RMA_ID = rl.M_RMA_ID) "
				+ " WHERE M_InOutLine_ID = " + inoutLine_id + " AND r.Processed = 'Y' AND r.DocStatus IN ('CO')"
				+ " and r.M_RMA_ID in (select M_RMA_ID from M_InOut) ");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(1) != null)
					returnedQty = rs.getBigDecimal(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return returnedQty;
	}

	public BigDecimal getAlreadyReturnedQty_Order(int orderLine_ID) {

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		BigDecimal returnedQty = Env.ZERO;

		sql = new StringBuffer("");
		sql.append(" SELECT 	SUM(rl.movementQty)" + " FROM 	M_InoutLine rl"
				+ " JOIN M_Inout r ON (r.M_Inout_ID = rl.M_Inout_ID)" + " join M_RMA rm on (rm.M_RMA_ID=r.M_RMA_ID)"
				+ " join M_RMALine rml on (rm.M_RMA_ID=rml.M_RMA_ID and rml.M_RMALine_ID=rl.M_RMALine_ID)"
				+ " JOIN M_InoutLine iol ON (iol.M_InoutLine_ID = rml.M_InoutLine_ID)"
				+ " WHERE 	r.docstatus in ('CO','CL')" + " AND r.Processed = 'Y' AND r.DocStatus IN ('CO')"
				+ " AND rl.line < 9000000 and iol.C_OrderLine_ID=" + orderLine_ID);

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(1) != null)
					returnedQty = rs.getBigDecimal(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return returnedQty;
	}

	public ArrayList getOrderLineOfSelectedShipment(String selectedList, int C_Order_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
		/*
		 * sql.append( " SELECT C_OrderLine_ID,qtyordered,line " +
		 * " from C_OrderLine  "+ " WHERE C_Order_ID="+C_Order_ID+
		 * " and line < 9000000 and C_OrderLine_ID not in ("+selectedList+")");
		 */
		sql.append(" SELECT distinct C_OrderLine_ID,qtyordered " + "	-coalesce((  SELECT 	SUM(rl.movementQty)"
				+ " FROM 	M_InoutLine rl" + " JOIN M_Inout r ON (r.M_Inout_ID = rl.M_Inout_ID)"
				+ " join M_RMA rm on (rm.M_RMA_ID=r.M_RMA_ID)"
				+ " join M_RMALine rml on (rm.M_RMA_ID=rml.M_RMA_ID and rml.M_RMALine_ID=rl.M_RMALine_ID)"
				+ " JOIN M_InoutLine iol ON (iol.M_InoutLine_ID = rml.M_InoutLine_ID)"
				+ " WHERE 	 r.docstatus in ('CO','CL')" // rm.inOut_ID = io.M_Inout_ID and
				+ " AND r.Processed = 'Y' AND r.DocStatus IN ('CO','CL')"
				+ " AND rl.line < 9000000 and iol.C_OrderLine_ID=ol.C_OrderLine_ID),0) "
				+ "  -(SELECT coalesce(sum(rl.qtyinvoiced),0) FROM 	C_InvoiceLine rl "
				+ " JOIN C_Invoice r ON (r.C_Invoice_ID = rl.C_Invoice_ID) "
				+ " WHERE r.Processed = 'Y' AND r.DocStatus IN ('CO','CL')"
				+ " AND line < 9000000 and (case when rl.C_OrderLine_ID is null or C_OrderLine_ID <= 0 then rl.M_Product_ID=ol.M_Product_ID else  rl.C_OrderLine_ID=ol.C_OrderLine_ID end)"
				+ " AND r.C_Order_ID=" + C_Order_ID + "  " + " AND r.DocStatus IN ('CO','CL') "
				+ "and (Select docbasetype from C_DocType where C_DocType_ID=r.C_DocType_ID)::text='ARC'"
				+ ") as returnQty " + " from C_OrderLine  ol "
				+ " join C_Order ordr on (ordr.C_Order_ID=ol.C_Order_ID) "
				// + " join M_Inout io on (io.C_Order_ID=ordr.C_Order_ID and io.docstatus in
				// ('CO','CL')) "
				+ " WHERE ordr.C_Order_ID=" + C_Order_ID + " and line < 9000000 and C_OrderLine_ID not in ("
				+ selectedList + ")");

		System.out.println("getOrderLineinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();

				line.add(rs.getInt(1));
				line.add(rs.getBigDecimal(2));
				selectedProdList.add(line);

				String key = "" + rs.getInt(1);
				if (!selectedProdList_map.containsKey(key)) {
					selectedProdList_map.put(key, rs.getBigDecimal(2));
				} else {
					BigDecimal preAmt = ((BigDecimal) selectedProdList_map.get(key)).add(rs.getBigDecimal(2));
					selectedProdList_map.put(key, preAmt);
				}
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return data;
	}

	public ArrayList getOrder_DiscountSchemaList(int C_Order_ID) {
		ArrayList schemaList = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql.append("Select distinct M_DiscountSchema_ID " + " from  	C_OrderLine  ol  "
				+ " join C_Order ordr on (ordr.C_Order_ID=ol.C_Order_ID)  " + " WHERE 	ordr.C_Order_ID=" + C_Order_ID
				+ " and line >= 9000000  ");

		System.out.println("getOrderLineinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				schemaList.add(rs.getInt(1));

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return schemaList;
	}

	public ArrayList getOrder_DiscountSchemaBreakList(int C_Order_ID, int M_discountSchemaID) {
		ArrayList schemaBreakList = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql.append("Select distinct M_DiscountSchemaBreak_ID " + " from  	C_OrderLine  ol  "
				+ " join C_Order ordr on (ordr.C_Order_ID=ol.C_Order_ID)  " + " WHERE 	ordr.C_Order_ID=" + C_Order_ID
				+ " and line >= 9000000  " + " and M_DiscountSchema_ID = " + M_discountSchemaID);

		System.out.println("getOrderLineinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getInt(1) > 0)
					schemaBreakList.add(rs.getInt(1));

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return schemaBreakList;
	}

	public BigDecimal getDiscountAmt(int C_Order_ID, int discountProductID, String type, String disc_cat) {

		StringBuffer sql = new StringBuffer("");
		String sqlExt1 = "";

		BigDecimal totalQty = Env.ZERO;

		sql = new StringBuffer("");

		/*
		 * if(type.equals("P")){ sql.append(
		 * " SELECT sum(qtyordered) qtyordered from C_OrderLine  "+
		 * " WHERE C_Order_ID="+C_Order_ID+
		 * " and line >= 9000000 and M_Product_ID = "+discountProductID ); } else{
		 * if(type.equals("C")){ sql.append(
		 * " SELECT sum(linenetamt) qtyordered from C_OrderLine  "+
		 * " WHERE C_Order_ID="+C_Order_ID+
		 * " and line >= 9000000 and C_Charge_ID = "+discountProductID ); } }
		 */
		if (type.equals("P")) {
			sql.append(" Select sum(qtyordered-returnQty-notShippedReturnQty) as qtyReturn From ("
					+ " SELECT (qtyordered) qtyordered " + " ,coalesce((  SELECT 	SUM(rl.movementQty) "
					+ " FROM 	M_InoutLine rl " + " JOIN M_Inout r ON (r.M_Inout_ID = rl.M_Inout_ID) "
					+ " join M_RMA rm on (rm.M_RMA_ID=r.M_RMA_ID) "
					+ " WHERE 	rm.inOut_ID in (Select io.M_Inout_ID from M_Inout io where io.C_Order_ID=" + C_Order_ID
					+ " and io.docstatus in ('CO','CL'))  and r.docstatus in ('CO','CL') "
					+ " AND r.Processed = 'Y' AND r.DocStatus IN ('CO','CL') "
					+ " AND line >= 9000000 and rl.M_Product_ID=ol.M_Product_ID "
					+ " Group By M_Product_ID ),0) as returnQty "
					+ " ,(SELECT coalesce(sum(rl.qtyinvoiced),0) FROM 	C_InvoiceLine rl "
					+ "  JOIN C_Invoice r ON (r.C_Invoice_ID = rl.C_Invoice_ID) "
					+ " WHERE 	r.Processed = 'Y' AND r.DocStatus IN ('CO','CL') "
					+ " AND line >= 9000000 and rl.M_Product_ID=" + discountProductID + "  AND r.C_Order_ID="
					+ C_Order_ID + "  AND r.DocStatus IN ('CO','CL') "
					+ " and (Select docbasetype from C_DocType where C_DocType_ID=r.C_DocType_ID)::text='ARC'"
					+ ") as notShippedReturnQty " + " from 	C_OrderLine  ol "
					+ " join C_Order ordr on (ordr.C_Order_ID=ol.C_Order_ID) "
					// + " join M_Inout io on (io.C_Order_ID=ordr.C_Order_ID and io.docstatus in
					// ('CO','CL')) "
					+ " WHERE 	ordr.C_Order_ID=" + C_Order_ID + " and ol.M_Product_ID > 0 "
					+ " and line >= 9000000 and M_Product_ID = " + discountProductID + " )p "
					+ " Having sum(qtyordered-returnQty-notShippedReturnQty)  > 0");
		} else {
			if (type.equals("C")) {
				sql.append(" Select coalesce(qtyReturn,0) from  ( Select sum(qtyordered)"
						+ " -coalesce(( SELECT 	SUM(rl.linenetamt) " + " FROM 	C_InvoiceLine rl "
						+ " JOIN C_Invoice r ON (r.C_Invoice_ID = rl.C_Invoice_ID) "
						+ " WHERE r.Processed = 'Y' AND r.DocStatus IN ('CO','CL')"
						+ " AND line >= 9000000 and rl.C_Charge_ID= " + discountProductID
						+ " 	 AND (r.C_Invoice_ID in ( SELECT distinct r.C_Invoice_ID" + " FROM 	C_InvoiceLine rl "
						+ " JOIN C_Invoice r ON (r.C_Invoice_ID = rl.C_Invoice_ID) "
						+ " join M_InOutLIne ml on (rl.M_InOutLIne_ID=ml.M_InOutLIne_ID) "
						+ " join M_Inout i on (i.M_Inout_ID=ml.M_Inout_ID) "
						+ " join M_RMA rm on (rm.M_RMA_ID=i.M_RMA_ID) "
						+ " join M_Inout io on (io.M_Inout_ID=rm.inout_ID) "
						+ " JOIN C_Order odr ON (io.C_Order_ID = odr.C_Order_ID) " + " WHERE 	odr.C_Order_ID="
						+ C_Order_ID + " AND r.Processed = 'Y' AND r.DocStatus IN ('CO','CL'))"
						+ " or r.C_Invoice_ID in (SELECT distinct r.C_Invoice_ID FROM C_Invoice r   WHERE r.C_Order_ID="
						+ C_Order_ID
						+ "  AND r.DocStatus IN ('CO','CL') and (Select docbasetype from C_DocType where C_DocType_ID=r.C_DocType_ID)::text='ARC') )"
						+ " ),0) as qtyReturn" + " From (" + " SELECT 	(linenetamt) qtyordered"

						+ " from 	C_OrderLine  ol " + " join C_Order ordr on (ordr.C_Order_ID=ol.C_Order_ID) "
						// + " join M_Inout io on (io.C_Order_ID=ordr.C_Order_ID and io.docstatus in
						// ('CO','CL')) "
						+ " WHERE 	ordr.C_Order_ID=" + C_Order_ID + " and ol.C_Charge_ID > 0 "
						+ " and line >= 9000000 and ol.C_Charge_ID = " + discountProductID
						+ " and (Select discount_category from M_DiscountSchema where M_DiscountSchema_ID=ol.M_DiscountSchema_ID) = '"
						+ disc_cat + "'" + " )p " + " )t where coalesce(qtyReturn,0)  != 0  ");
			}
		}
		System.out.println("getOrderLineinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(1) != null)
					totalQty = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return totalQty;
	}

	private boolean shipment_Save(String trxName, int rec_ID) {

		boolean isCommit = true;
		try {
			// get dated timestamp

			MRMA mRMA = new MRMA(Env.getCtx(), rec_ID, get_TrxName());

			// ===========Added by Shusmita on 26-11-2019
			Timestamp DateTrx = null;
			if (mRMA.get_Value("ReturnDate") != null) {
				DateTrx = (Timestamp) mRMA.get_Value("ReturnDate");
			}

			int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
			// Organization
			Object orgFieldvalue = null;
			orgFieldvalue = orgField.getValue();
			int AD_Org_ID = Integer.valueOf(orgFieldvalue + "").intValue();

			m_C_BPartner_ID = mRMA.getC_BPartner_ID();

			MBPartner mBPartner = null;
			if (m_C_BPartner_ID != 0) {
				mBPartner = new MBPartner(ctx, m_C_BPartner_ID, get_TrxName());
			}
			int priceList_ID = 0;

			boolean isSalesOrderCreated = false;
			BigDecimal TotalQty = Env.ZERO;
			BigDecimal TotalSalesQty = Env.ZERO;

			String productName = "";
			MProduct product1 = null;
			int DocType_ID = 0;
			String MovementType = "";
			int minoutId = 0;
			Savepoint sp1 = null;
			try {
				boolean isAtLeastOneSelected = false;
				String description = "";
				MOrder mOrder = null;
				MInOutExt mInout = null;
				String mInoutDocNo_str = "";
				BigDecimal grandTotal = Env.ZERO;

				// MInvoice inv =new MInvoice(Env.getCtx(),m_Invoice_ID,null);
				// MOrder ordr=new MOrder(Env.getCtx(),inv.getC_Order_ID(), null);

				MInOut prevMR = new MInOut(Env.getCtx(), mRMA.getInOut_ID(), get_TrxName());
				MOrder ordr = new MOrder(Env.getCtx(), prevMR.getC_Order_ID(), get_TrxName());
				boolean IsSOTrx = prevMR.isSOTrx();
				int C_DocType_ID = 0;

				if (IsSOTrx == true) {
					DocType_ID = getDocType_ID("MM Customer Return"); // 1000015;//only 3.6
					MovementType = "C+";
				} else {
					DocType_ID = getDocType_ID("MM Vendor Return"); // 1000013;//Vendor Return3.6+3.5 same
					MovementType = "V-";
				}

				String m_attributesetInsFromId_str = "";
				int M_AttributeSetInstance_ID = 0;
				String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name");
				BigDecimal salesQty = Env.ZERO;
				// boolean IsSOTrx=false;
				ArrayList billInv_List = new ArrayList();
				if (hm.containsKey(rec_ID)) {
					billInv_List = (ArrayList) hm.get(rec_ID);
				}

				// if(productList!=null)
				if (billInv_List != null) {
					mInout = new MInOutExt(Env.getCtx(), 0, trxName);
					if (description != null && (description.equals("null") || description.equals(""))) {
						description = description + "";
					} else {
						description = description + "\n";
					}
					mInout.setIsSOTrx(IsSOTrx);
					mInout.setDescription(description);
					mInout.setBPartner(mBPartner);
					mInout.setDocAction(mInout.DOCACTION_Complete);
					mInout.setIsApproved(true);
					mInout.setDeliveryRule(ordr.DELIVERYRULE_Availability);
					mInout.setM_RMA_ID(rec_ID);
					mInout.setSendEMail(false);

					mInout.setAD_Org_ID(AD_Org_ID);
					/// mInout.setM_Warehouse_ID(ordr.getM_Warehouse_ID());
					mInout.setM_Warehouse_ID(prevMR.getM_Warehouse_ID());
					mInout.setDateAcct(DateTrx);
					mInout.setMovementDate(DateTrx);
					mInout.setMovementType(MovementType);
					mInout.setC_DocType_ID(DocType_ID); // =====MM Customer Return // 1000015
					mInout.setDeliveryRule("A");
					mInout.setDeliveryViaRule("P");
					mInout.setFreightCostRule("I");
					mInout.setIsInDispute(false);
					mInout.setIsInTransit(false);
					mInout.setIsPrinted(false);
					mInout.setPriorityRule("5");
					mInout.setProcessed(false);
					mInout.setSalesRep_ID(ordr.getSalesRep_ID());

					mInout.setUser2_ID(prevMR.getUser2_ID());
					mInout.setUser1_ID(prevMR.getUser1_ID());
					//
					mInout.setPOReference(prevMR.getDocumentNo());
					//
					boolean isSaveSO = mInout.save();
					minoutId = mInout.get_ID();

					if (!isSaveSO) {
						System.out.println("Sales Order not saved");
						info = info + "Sales Order not saved";
						isCommit = false;
					} else {
						isSalesOrderCreated = true;
						minoutId = mInout.get_ID();
						p_M_InOut_ID = mInout.get_ID();
						mInoutDocNo_str = mInout.getDocumentNo();
						global_Info = global_Info + "\n Receive Doc No : " + mInoutDocNo_str + "\n";
						findRma(get_TrxName(), rec_ID);
					}
				}
				System.out.println("mSalesOrderId::" + minoutId);
				int LineNo = 10;
				int createdLine = 0;
				BigDecimal lineNetAmt = Env.ZERO;

				for (int i = 0; i < rma_productList.size() && isCommit != false; i++) {
					{

						Vector rmalineProductLine = (Vector) rma_productList.get(i);
						MInOutLineExt premInoutLine = null;
						MInOutLineExt mInoutLine = null;
						boolean isSave_mInoutLineLine = false;

						String aaa = String.valueOf(rmalineProductLine.get(0));
						int inoutLine_ID = (Integer.parseInt(aaa));
						premInoutLine = new MInOutLineExt(Env.getCtx(), inoutLine_ID, get_TrxName());
						
						MInOutLine mInoutLine1 = new MInOutLine(mInout);
						mInoutLine = new MInOutLineExt(Env.getCtx(), mInoutLine1.get_ID(), get_TrxName());
						mInoutLine.setM_InOut_ID(mInout.get_ID());
						M_Locator_ID = premInoutLine.getM_Locator_ID();
						aaa = String.valueOf(rmalineProductLine.get(1));
						int rmaline_ID = (Integer.parseInt(aaa));
						mInoutLine.setM_RMALine_ID(rmaline_ID);

						mInoutLine.setAD_Org_ID(AD_Org_ID);
						mInoutLine.setM_Warehouse_ID(premInoutLine.getM_Warehouse_ID());
						mInoutLine.setM_Product_ID(premInoutLine.getM_Product_ID());
						MProduct mp = new MProduct(Env.getCtx(), premInoutLine.getM_Product_ID(), trxName);
						mInoutLine.setC_UOM_ID(mp.getC_UOM_ID());
						mInoutLine.setM_AttributeSetInstance_ID(premInoutLine.getM_AttributeSetInstance_ID());
						BigDecimal salesQty1 = Env.ZERO;
						aaa = String.valueOf(rmalineProductLine.get(2));
						salesQty1 = new BigDecimal((String) aaa);
						mInoutLine.setQtyEntered(salesQty1);
						mInoutLine.setMovementQty(salesQty1);
						mInoutLine.setLine(LineNo);
						mInoutLine.setIsInvoiced(false);
						mInoutLine.setIsDescription(false);
						mInoutLine.setM_Locator_ID(premInoutLine.getM_Locator_ID());
						mInoutLine.setProcessed(false);
						/// shyamal
						mInoutLine.setC_Activity_ID(premInoutLine.getC_Activity_ID());
						mInoutLine.setUser1_ID(premInoutLine.getUser1_ID());
						mInoutLine.setUser2_ID(premInoutLine.getUser2_ID());
						///
						isSave_mInoutLineLine = mInoutLine.save();
						if (!isSave_mInoutLineLine) {
							isCommit = false;
							String msg = ""+CLogger.retrieveError().getName();
							info=info+"<br><font color=red> @ERROR@ <br>"+msg+"</font>"+"\n";
//							info = info + "\n<font color=red size=3>Error : SalesOrder :" + mInoutDocNo_str
//									+ "(Line Not Saved) Not Completed.\n" + "" + "The reason May be:"
//									+ Msg.translate(ctx, mInout.getProcessMsg()) + "\n Please Contact System Admin\n";
						} else {
							LineNo += 10;
							createdLine += 1;
						}
					}
				}

				// start processes
				System.out.println("mSalesOrderId:" + minoutId);
				boolean isUpdateSO = false;
				if (minoutId > 0 && isCommit != false) {
					if (!info.contains("Error")) {
						mInout.setDocAction(mInout.DOCACTION_Complete);
						boolean isProcessed = false;
						isProcessed = mInout.processIt(mInout.DOCACTION_Complete);
						// all process
						if (!isProcessed) {
							isCommit = false;
							System.out.println("Shipment Order not Updated.");
							info = info + "\n<font color=red size=3>Error : Shipment :" + mInoutDocNo_str
									+ " Not Saved & Not Completed.\n" + "" + "The reason May be:"
									+ Msg.translate(ctx, mInout.getProcessMsg()) + "\n Please Contact System Admin\n";
						} else {
							String mess = "";
							mInout.setDescription(mRMA.getDescription()); // mess
							isUpdateSO = mInout.save();
							if (!isUpdateSO) {
								isCommit = false;
								System.out.println("Sales Order not Updated.");
								info = info + "\n<font color=red size=3>Error : SalesOrder :" + mInoutDocNo_str
										+ " Not Saved & Not Completed.\n" + "" + "The reason May be:"
										+ Msg.translate(ctx, mInout.getProcessMsg())
										+ "\n Please Contact System Admin\n";
							}
						}
					} else {
						System.out.println("Error");
						isSave = false;
						isCommit = false;
					}
				}
				System.out.println("minoutId process  end\n\n\n\n\n\n======================================");
				if (p_M_InOut_ID != 0 && isCommit != false) {
					boolean issaved = createInvoice(trxName, rec_ID);
					p_M_InOut_ID = 0;
					if (issaved == false) {
						isSave = false;
						isCommit = false;
					}
				}
			} catch (Exception ex) {
				isSave = false;
				isCommit = false;
			}
		} catch (Exception e1) {
			e1.printStackTrace();
			isCommit = false;
		}

		return isCommit;
	}

	private boolean createInvoice(String trxName, int rec_ID) {

		boolean isCommit = true;
		
		getPriceLists();
		if (p_M_InOut_ID == 0)
			throw new IllegalArgumentException("No Shipment");
		MInOutExt ship = new MInOutExt(Env.getCtx(), p_M_InOut_ID, trxName);
		MInOutLine shipLine = new MInOutLine(ship);
		Timestamp DateTrx = ship.getDateAcct();
		if (ship.get_ID() == 0)
			throw new IllegalArgumentException("Shipment not found");
		if (!MInOut.DOCSTATUS_Completed.equals(ship.getDocStatus()))
			throw new IllegalArgumentException("Shipment not completed");

		MInvoiceExt invoice = new MInvoiceExt(ship, null);
		invoice.setDocStatus(invoice.DOCSTATUS_Drafted);
		invoice.setDocAction(invoice.DOCACTION_Complete);
		invoice.setDateInvoiced(DateTrx);
		invoice.setDateAcct(DateTrx);
		
		int C_DocType_ID = 0;
		boolean IsSOTrx = ship.isSOTrx();

		if (IsSOTrx == true) {
			C_DocType_ID = getDocType_ID("AR Credit Memo");
		} else {
			C_DocType_ID = getDocType_ID("AP CreditMemo");
		}
		invoice.setC_DocType_ID(C_DocType_ID);
		invoice.setC_DocTypeTarget_ID(C_DocType_ID);

		int aa = ship.getM_RMA_ID();
		if (p_M_PriceList_ID != 0 && ship.getM_RMA_ID() != 0)
			invoice.setM_PriceList_ID(p_M_PriceList_ID);

		//
		invoice.setM_RMA_ID(ship.getM_RMA_ID());
		//
		if (!invoice.save()) {
			info = info + " Can not save Invoice";
		}
		MInOutLine[] shipLines = ship.getLines(false);
		for (int i = 0; i < shipLines.length; i++) {
			MInOutLine sLine = shipLines[i];
			if (sLine.getM_RMALine_ID() > 0) {
				MInvoiceLineExt line = new MInvoiceLineExt(invoice);
				line.setShipLine(sLine);
				if (sLine.sameOrderLineUOM())
					line.setQtyEntered(sLine.getQtyEntered());
				else
					line.setQtyEntered(sLine.getMovementQty());
				line.setQtyInvoiced(sLine.getMovementQty());
 
				/// shyamal
				line.setC_Activity_ID(sLine.getC_Activity_ID());
				line.setUser1_ID(sLine.getUser1_ID());
				line.setUser2_ID(sLine.getUser2_ID());
				line.setC_Tax_ID(sLine.getM_RMALine().getC_Tax_ID());
				///
				line.setM_RMALine_ID(sLine.getM_RMALine_ID());
				///
				///
				///
				MInOutLineExt rma_grnLine = new MInOutLineExt(Env.getCtx(), sLine.getM_RMALine().getM_InOutLine_ID(), get_TrxName());
				MOrderLine ol = new MOrderLine(Env.getCtx(),rma_grnLine.getC_OrderLine_ID(), get_TrxName()) ;
				//
//				BigDecimal totalPOamt=  ol.getPriceEntered().multiply(ol.getQtyOrdered());
//				if(ol.getVDSexcluding())
//					totalPOamt=totalPOamt.add(ol.getcalculatedVAT_Amt());
//
//				if(ol.getTDSexcluding())
//					totalPOamt=totalPOamt.add(ol.getTaxAmt());
//				
//				invPrice = totalPOamt.divide(ol.getQtyOrdered(),10,BigDecimal.ROUND_HALF_EVEN);
				line.setPriceEntered(ol.getPriceEntered());
				line.setPriceActual(ol.getPriceActual());
				//end
				
				//
				line.set_ValueOfColumn("TDSIncluding", ol.get_Value("TDSIncluding"));
				line.set_ValueOfColumn("TDSexcluding", ol.get_Value("TDSexcluding"));
				line.set_ValueOfColumn("TDSexempted", ol.get_Value("TDSexempted"));
				line.set_ValueOfColumn("VATRate", ol.get_Value("VATRate"));
				line.set_ValueOfColumn("SupplementaryDuty", ol.get_Value("SupplementaryDuty"));
				line.set_ValueOfColumn("VDSIncluding", ol.get_Value("VDSIncluding"));
				line.set_ValueOfColumn("VDSexcluding", ol.get_Value("VDSexcluding"));
				line.set_ValueOfColumn("VDSexempted", ol.get_Value("VDSexempted"));
				line.set_ValueOfColumn("IsTariffRate", ol.get_Value("IsTariffRate"));
				
				if (!line.save()) {
					info = info + " Can not save Invoice";
					isCommit = false;
				}
				
				
			}
		}

		String inv = invoice.getDocumentNo();
		invoice.setDocAction(invoice.DOCACTION_Complete);

		boolean isProcessed = false;
		try {

			isProcessed = invoice.processIt(invoice.DOCACTION_Complete);
			if (isProcessed) {
				invoice.setDocStatus("CO");
				invoice.save();
				global_Info = global_Info + "\n Invoice Doc No : " + invoice.getDocumentNo() + "\n";

				// =======================Allocation Entry
				BigDecimal writeOffAmt = Env.ZERO;
				MRMA rma = new MRMA(Env.getCtx(), rec_ID, null);
				int m_Invoice_ID = 0;

				if (rma.get_ValueAsInt("C_Invoice_ID") > 0) {
					m_Invoice_ID = rma.get_ValueAsInt("C_Invoice_ID");

					MInvoice m_inv = new MInvoice(Env.getCtx(), m_Invoice_ID, null);

					if (m_inv.isPaid() != true) {
						// MInvoice m_inv=new MInvoice(Env.getCtx(),m_Invoice_ID,null);
						BigDecimal unallocatedAmt = m_inv.getGrandTotal().subtract(getUnAllocatedAmount(m_Invoice_ID));
						BigDecimal alloc_amt1 = invoice.getGrandTotal();
						BigDecimal alloc_amt = Env.ZERO;

						if (alloc_amt1.compareTo(unallocatedAmt) > 0) {
							alloc_amt = unallocatedAmt;
						} else {
							alloc_amt = alloc_amt1;
						}

						BigDecimal overUnderAmt = unallocatedAmt.subtract(alloc_amt);
						BigDecimal overUnderAmt1 = alloc_amt1.subtract(alloc_amt);

						if (isCommit != false) {
							MAllocationHdr alloc = new MAllocationHdr(Env.getCtx(), 0, trxName);
							alloc.setAD_Org_ID(m_inv.getAD_Org_ID());
							alloc.setC_Currency_ID(322); // BDT
							alloc.setDateAcct(DateTrx);
							alloc.setDateTrx(DateTrx);
							boolean isAllocSave = alloc.save();
							if (!isAllocSave) {
								info = info + "\n<font color=red size=3>Error :Allocation header not saved.</font>";
								isCommit = false;
							}

							if (alloc != null && alloc.getC_AllocationHdr_ID() > 0 && isCommit != false) {
								MAllocationLine aLine = new MAllocationLine(Env.getCtx(), 0, trxName);
								aLine.setAD_Org_ID(m_inv.getAD_Org_ID());
								aLine.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());
								aLine.setC_BPartner_ID(m_C_BPartner_ID);
								aLine.setC_Invoice_ID(m_inv.getC_Invoice_ID());
								aLine.setDateTrx(DateTrx);
								// aLine.setC_Payment_ID(pay.getC_Payment_ID());
								if (overUnderAmt.compareTo(Env.ONE) < 0) {
									writeOffAmt = overUnderAmt;
									overUnderAmt = Env.ZERO;
								}
								if (invoice.isSOTrx() == true) {
									aLine.setAmount(alloc_amt);
									aLine.setWriteOffAmt(writeOffAmt);
									aLine.setOverUnderAmt(overUnderAmt);
								} else {
									aLine.setAmount(alloc_amt.negate());
									aLine.setWriteOffAmt(writeOffAmt.negate());
									aLine.setOverUnderAmt(overUnderAmt.negate());

								}
								if (!aLine.save()) {
									info = info + "\n<font color=red size=3>Error :Allocation Line not saved for inv : "
											+ m_inv.getDocumentNo() + "</font>";
									isCommit = false;
								}

								MAllocationLine aLine1 = new MAllocationLine(Env.getCtx(), 0, trxName);
								aLine1.setAD_Org_ID(invoice.getAD_Org_ID());
								aLine1.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());
								aLine1.setC_BPartner_ID(m_C_BPartner_ID);
								aLine1.setC_Invoice_ID(invoice.getC_Invoice_ID());
								aLine1.setDateTrx(DateTrx);
								// aLine.setC_Payment_ID(pay.getC_Payment_ID());
								if (overUnderAmt1.compareTo(Env.ONE) < 0) {
									writeOffAmt = overUnderAmt1;
									overUnderAmt1 = Env.ZERO;
								}
								if (invoice.isSOTrx() == false) {
									aLine1.setAmount(alloc_amt);
									aLine1.setWriteOffAmt(writeOffAmt);
									aLine1.setOverUnderAmt(overUnderAmt1);
								} else {
									aLine1.setAmount(alloc_amt.negate());
									aLine1.setWriteOffAmt(writeOffAmt.negate());
									aLine1.setOverUnderAmt(overUnderAmt1.negate());

								}
								if (!aLine1.save()) {
									info = info + "\n<font color=red size=3>Error :Allocation Line not saved for inv : "
											+ invoice.getDocumentNo() + "</font>";
									isCommit = false;
								}
							}
							if (alloc != null && alloc.getC_AllocationHdr_ID() > 0) {
								String docstatus = alloc.completeIt();
								if (docstatus.equals(alloc.DOCSTATUS_Completed)) {
									alloc.setDocStatus(docstatus);
									if (!alloc.save()) {
										info = info + "Allocation header not saved";
										isCommit = false;
									}
								} else {
									info = info + "\n<font color=red size=3>Error :Allocation not completed.</font>";
									isCommit = false;
								}
							}
						}
					}
				}

				// =====End Allocation Save
			} else {
				isCommit = false;
				info = info + " Can not save Invoice";

			}
		} catch (Exception ex) {
			isSave = false;
			isCommit = false;
		}
		return isCommit;
	}

}
