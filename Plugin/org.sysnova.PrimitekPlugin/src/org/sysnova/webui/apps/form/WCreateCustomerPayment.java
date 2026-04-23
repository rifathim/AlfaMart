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
 * @work- This form to create payment for one or more than one invoice  *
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
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.util.Callback;
import org.adempiere.webui.AdempiereWebUI;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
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
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MAttachment;
import org.compiere.model.MAttachmentEntry;
import org.compiere.model.MBPartner;
import org.compiere.model.MBankAccount;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrg;
import org.compiere.model.MPayment;
import org.compiere.model.MPeriod;
import org.compiere.model.MRefList;
import org.compiere.model.MUser;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.model.MPaymentExt;
import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.UploadEvent;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

/*
 * Author: Ayesha
 */
public class WCreateCustomerPayment extends CustomViewFormFactory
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
	private static CLogger log = CLogger.getCLogger(WCreateCustomerPayment.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList invList = new ArrayList();
	private ArrayList invIDList = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

	private Groupbox grpSelectionPanel = new Groupbox();

	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName = "WCreateVendorPayment";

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

	private Label bankAccLabel = new Label("Account");
//	private Listbox bankAccField = new Listbox();

	private Label trxDateLabel = new Label("Pay Date");
	private WDateEditor trxDateField = new WDateEditor();

	private Label bpartnerLabel = new Label("Partner");// new Label("Business Partner");
	private WSearchEditor bpartnerField = null;

	private Label payAmtLabel = new Label("Payment Amount");
	private WNumberEditor payAmtField = new WNumberEditor();

	private Label actualPayAmtLabel = new Label("Actual Payment Amount");
	private WNumberEditor actualPayAmtField = new WNumberEditor("actualPayAmtField", false, false, true,
			DisplayType.Quantity, "");;

	private Label invLabel = new Label("Invoice");
	// private WSearchEditor invField = null;
	// private Textbox invField = new Textbox();

	private Label payToLabel = new Label("Pay To");
	private Textbox payToField = new Textbox();

	private Label descLabel = new Label("Description");
	private Textbox descField = new Textbox();

	private Label billNoLabel = new Label("Instrument No");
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

	private Label instrumentLabel = new Label("Mode");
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

	private Label bankLabel = new Label("Partner Bank");
	private Listbox bankField = new Listbox();

	int tenderno = 0;
	int C_bank_ID = 0;

	int ad_ref_List_ID = 0;

	private MAttachment m_attachment = null;

	private Label regionLabel = new Label("Area");
	private Listbox regionListField = new Listbox();
	int region_ID = 0;
	// private Listbox bpartnerList = new Listbox();
	private Label searchDocTypeLabel = new Label("Document Type");
	private Listbox searchDocTypeField = new Listbox();
	private Label invoiceLabel = new Label("With Invoice");// Payment With Invoice
	private Checkbox isInvoice = new Checkbox();
	private Label advLabel = new Label("Is Advance");
	private Checkbox isAdvPay = new Checkbox();
	int adv_C_Charge_ID = 0;
	private Label chargeLabel = new Label("Charge");
	private Listbox chargeField = new Listbox();
	int APinv_C_DocType_ID = 0;
	private Listbox invField = new Listbox();
	int C_BP_Group_ID = 0;
	private Label bpgLabel = new Label("BP Group");
	private Listbox bpgField = new Listbox();
	private Label addressLabel = new Label("Address");
	private Label addressField = new Label();

	private Label BranchLabel = new Label("Branch");
	private Label BranchNameLabel = new Label("");

	private WTableDirEditor bankAcctSearch = null;
	private ArrayList invLabelList = new ArrayList();

	private Label chequeBookLabel = new Label("Cheque Book");
	private Listbox chequeBookField = new Listbox();
	int T_ChequeBook_ID = 0;
	private Label chequeBookPagesLabel = new Label("Cheque No");
	private Listbox chequeBookPagesField = new Listbox();
	int T_ChequeBookPages_ID = 0;

	String chequeno = "";
	private Button addInvBtn = new Button();
	/////////////////////////////////////////////////////////////
	private Label TotalLabel = new Label("Total");
	// private Label TotalField = new Label();
	private Groupbox grpTotal = new Groupbox();
	Panel TotalListPanel = new Panel();
	Grid TotalLayout = new Grid();
	Rows TotalRows = TotalLayout.newRows();
	Row TotalRow = null;
	BigDecimal totalAmt = Env.ZERO;

	private Label TotalpayField = new Label();
	private Label TotalunallocField = new Label();
	private Label TotalinvoiceamtField = new Label();
	private Label TotalunderamtField = new Label();

	// =====================
	private Label OrderRefLabel = new Label("Order");
	private Listbox OrderRefField = new Listbox();
	int order_ID = 0;

	private Label PIRefLabel = new Label("Proforma Invoice");
	private Listbox PIRefField = new Listbox();
	int piref_ID = 0;

	private Label LCRefLabel = new Label("LC");
	private Listbox LCRefField = new Listbox();
	int LCRef_ID = 0;

	// =========================
	public WCreateCustomerPayment() {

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
			// APinv_C_DocType_ID = getAPInvDoctype("AP Invoice")
			createMainPanel();
			createSelectionPanel();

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
		Env.setContext(Env.getCtx(), form.getWindowNo(), "C_BP_Group_ID", 0);
		String validationcode = " C_BPartner.isActive='Y' and C_BPartner.C_BP_Group_ID = @C_BP_Group_ID@ ";
		MLookup partnerL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 2893 /* C_bpartner.C_bpartner_ID */,
				DisplayType.Table, Env.getLanguage(Env.getCtx()), "C_BPartner_ID", 200175 /* C_BPartner Vendors */,
				false, validationcode);
		bpartnerSearch = new WTableDirEditor("C_BPartner_ID", true, false, true, partnerL);
		bpartnerSearch.addValueChangeListener(this);

		String ValidationCode1 = " C_BankAccount.isActive = 'Y' and "
				+ " C_BankAccount_ID in( Select C_BankAccount_ID  from C_BankAccount ba "
				+ " join C_Bank b on (b.C_Bank_ID=ba.C_Bank_ID) " + " where ba.ad_client_id=" + AD_Client_ID
				+ " and ba.AD_Org_ID= @AD_Org_ID@ " + " and b.isCash =@isCash@ )";

		MLookup acct = MLookupFactory.get(Env.getCtx(), m_WindowNo, 3077 /* C_BankAccount_ID.C_SalesRegion_ID */,
				DisplayType.TableDir, Env.getLanguage(Env.getCtx()), "C_BankAccount_ID",
				0 /* C_BankAccount_ID Customers */, false, ValidationCode1);
		bankAcctSearch = new WTableDirEditor("C_BankAccount_ID", true, false, true, acct);
		bankAcctSearch.addValueChangeListener(this);

		df.setMaximumFractionDigits(2);
		df.setMinimumFractionDigits(2);
	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */
	Row row1invoice = null;
	Row row1charge = null;
	Row row1Ref = null;

	private void createSelectionPanel() {
		orgLabel.setValue("Organization"); // 17 June 09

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
		row1.setStyle("border-width:0.1px;background:#d7ecff");
		AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());
		orgField.setValue(AD_Org_ID);
		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 3);
		ZKUpdateUtil.setHflex(orgField.getComponent(), "true");
		orgLabel.setStyle("font-weight: bold");

		row1.appendCellChild(salesRepLabel, 1);
		row1.appendCellChild(salesRepField2, 3);
		salesRepLabel.setStyle("font-weight: bold");

		Sales_Rep_ID = loginUser_ID; // Env.getAD_User_ID(Env.getCtx());
		if (loginUser_ID == 0) {
			salesRepField2.setValue("System");
		}
		if (loginUser_ID > 0) {
			MUser usr = new MUser(Env.getCtx(), Sales_Rep_ID, null);
			salesRepField2.setValue(usr.getValue() + "-" + usr.getName());
		}

		row1.appendCellChild(invoiceLabel, 1);
		row1.appendCellChild(isInvoice, 3);
		isInvoice.addActionListener(this);
		invoiceLabel.setStyle("font-weight: bold");

		row1.appendCellChild(advLabel, 1);
		row1.appendCellChild(isAdvPay, 2);
		isAdvPay.addActionListener(this);
		advLabel.setStyle("font-weight: bold");

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#f0f8ff");

		row1.appendCellChild(bpgLabel, 1);
		bpgField.setRows(1);
		bpgField.setMold("select");
		KeyNamePair[] bpgFieldKeyNamePair = getBPGroup();

		for (int i = 0; i < bpgFieldKeyNamePair.length; i++) {
			bpgField.appendItem(bpgFieldKeyNamePair[i].getName(), bpgFieldKeyNamePair[i]);
		}
		row1.appendCellChild(bpgField, 3);
		bpgField.setStyle("width:250px");
		bpgField.addActionListener(this);
		bpgLabel.setStyle("font-weight: bold");

		row1.appendCellChild(bpartnerLabel, 1);
		/*
		 * bpartnerList.setRows(1); bpartnerList.setMold("select"); KeyNamePair[]
		 * bpFieldKeyNamePair = getbp();
		 * 
		 * for (int i = 0; i < bpFieldKeyNamePair.length; i++) {
		 * bpartnerList.appendItem(bpFieldKeyNamePair[i].getName(),
		 * bpFieldKeyNamePair[i]); } row1.appendCellChild(bpartnerList,3);
		 * bpartnerList.setStyle("width:250px"); bpartnerList.addActionListener(this);
		 */
		row1.appendCellChild(bpartnerSearch.getComponent(), 3);
		bpartnerLabel.setStyle("font-weight: bold");

		row1.appendCellChild(addressLabel, 1);
		row1.appendCellChild(addressField, 6);
		addressLabel.setStyle("font-weight: bold");

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#d7ecff");

		row1.appendCellChild(trxDateLabel, 1);
		row1.appendCellChild(trxDateField.getComponent(), 3);
		trxDateLabel.setStyle("font-weight: bold");

		instrumentField.setRows(1);
		instrumentField.setMold("select");
		instrumentField.setName("Instrument type");
		KeyNamePair[] refNamePair = getRef();

		for (int i = 0; i < refNamePair.length; i++) {
			instrumentField.appendItem(refNamePair[i].getName(), refNamePair[i]);
		}

		row1.appendCellChild(instrumentLabel, 1);
		row1.appendCellChild(instrumentField, 3);
		instrumentField.setWidth("250px");
		instrumentField.addActionListener(this);
		instrumentField.addEventListener(Events.ON_SELECT, this);
		instrumentLabel.setStyle("font-weight: bold");

		row1.appendCellChild(bankAccLabel, 1);
		/*
		 * bankAccField.setRows(1); bankAccField.setMold("select"); KeyNamePair[]
		 * bankAccFieldKeyNamePair = getBankAcc(); Object bankAccFieldvalue =null;
		 * getdefaultBankAcct_ID(); for (int i = 0; i < bankAccFieldKeyNamePair.length;
		 * i++) { bankAccField.appendItem(bankAccFieldKeyNamePair[i].getName(),
		 * bankAccFieldKeyNamePair[i]);
		 * 
		 * bankAccFieldvalue= bankAccFieldKeyNamePair[i].getKey(); int
		 * Bank_Account_ID=Integer.valueOf( bankAccFieldvalue+"").intValue();
		 * 
		 * if(defaultBankAcct_ID ==Bank_Account_ID) { bankAccField.setSelectedIndex(i);
		 * C_Bank_Account_ID = Bank_Account_ID; } }
		 * row1.appendCellChild(bankAccField,3); bankAccField.addActionListener(this);
		 * bankAccField.setStyle("width:250px");
		 */
		row1.appendCellChild(bankAcctSearch.getComponent(), 3);
		bankAccLabel.setStyle("font-weight: bold");

		row1.appendCellChild(BranchLabel, 1);
		row1.appendCellChild(BranchNameLabel, 2);
		BranchNameLabel.setValue("");
		BranchLabel.setStyle("font-weight: bold");

		searchDocTypeField.setRows(1);
		searchDocTypeField.setMold("select");

		KeyNamePair[] searchByFieldKeyNamePair = getDocType();

		for (int i = 0; i < searchByFieldKeyNamePair.length; i++) {
			searchDocTypeField.appendItem(searchByFieldKeyNamePair[i].getName(), searchByFieldKeyNamePair[i]);

			if (searchByFieldKeyNamePair != null && C_DocType_ID == 0) {
				if (searchByFieldKeyNamePair[i].getKey() != -1) {
					C_DocType_ID = searchByFieldKeyNamePair[i].getKey();
					searchDocTypeField.setSelectedIndex(i);
				}
			}
		}
		searchDocTypeField.addActionListener(this);
		searchDocTypeField.setStyle("width:250px");
		/*
		 * row1 = rows.newRow(); row1.setStyle("border-width:0.1px;background:#d7ecff");
		 * 
		 * chequeBookField.setRows(1); chequeBookField.setMold("select"); KeyNamePair[]
		 * CBPair = getChequeBook(C_Bank_Account_ID);
		 * 
		 * for (int i = 0; i < CBPair.length; i++) {
		 * chequeBookField.appendItem(CBPair[i].getName(), CBPair[i]); }
		 * 
		 * row1.appendCellChild(chequeBookLabel,1);
		 * row1.appendCellChild(chequeBookField,3); chequeBookField.setWidth("250px");
		 * chequeBookField.addActionListener(this);
		 * chequeBookField.addEventListener(Events.ON_SELECT, this);
		 * 
		 * chequeBookPagesField.setRows(1); chequeBookPagesField.setMold("select");
		 * KeyNamePair[] CBPPair = getChequeBookPages(T_ChequeBook_ID);
		 * 
		 * for (int i = 0; i < CBPPair.length; i++) {
		 * chequeBookPagesField.appendItem(CBPPair[i].getName(), CBPPair[i]); }
		 * 
		 * row1.appendCellChild(chequeBookPagesLabel,1);
		 * row1.appendCellChild(chequeBookPagesField,10);
		 * //row1.appendCellChild(chequeBookPagesField,3);
		 * 
		 * chequeBookPagesField.setWidth("250px");
		 * chequeBookPagesField.addActionListener(this);
		 * chequeBookPagesField.addEventListener(Events.ON_SELECT, this);
		 * 
		 * chequeBookField.setEnabled(false); chequeBookPagesField.setEnabled(false);
		 */

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#f0f8ff");
		row1.appendCellChild(bankLabel, 1);
		bankField.setRows(1);
		bankField.setMold("select");
		KeyNamePair[] bankFieldKeyNamePair = getBank();

		for (int i = 0; i < bankFieldKeyNamePair.length; i++) {
			bankField.appendItem(bankFieldKeyNamePair[i].getName(), bankFieldKeyNamePair[i]);
		}
		row1.appendCellChild(bankField, 3);
		bankField.addActionListener(this);
		bankField.setStyle("width:250px");
		bankLabel.setStyle("font-weight: bold");

		row1.appendCellChild(instrDateLabel, 1);
		row1.appendCellChild(instrDateField.getComponent(), 3);
		instrDateLabel.setStyle("font-weight: bold");

		row1.appendCellChild(billNoLabel, 1);
		row1.appendCellChild(billNoField, 3);
		billNoField.addEventListener(Events.ON_OK, this);
		billNoField.addEventListener(Events.ON_CHANGE, this);
		billNoField.setStyle("width:210px");
		billNoLabel.setStyle("font-weight: bold");

		bFile.setLabel("File to Load"); // Msg.getMsg(Env.getCtx(), "FileImportFile")
		bFile.setSclass("txt-btn");
		bFile.setTooltiptext(Msg.getMsg(Env.getCtx(), "FileImportFileInfo"));
		bFile.setUpload(AdempiereWebUI.getUploadSetting());
		bFile.addEventListener(Events.ON_UPLOAD, this);
		row1.appendCellChild(bFile, 3);
		bFile.setStyle("font-weight: bold");

		row1invoice = rows.newRow();
		row1invoice.setStyle("border-width:0.1px;background:#d7ecff");

		row1invoice.appendCellChild(invLabel, 1);
		invField.setRows(1);
		invField.setMold("select");
		KeyNamePair[] invFieldKeyNamePair = getUnpaidInv();

		for (int i = 0; i < invFieldKeyNamePair.length; i++) {
			invField.appendItem(invFieldKeyNamePair[i].getName(), invFieldKeyNamePair[i]);
		}
		invField.addEventListener(Events.ON_SELECT, this);
		invField.setEnabled(false);
		invField.setStyle("width:500px");
		row1invoice.appendCellChild(invField, 6);
		invLabel.setStyle("font-weight: bold");

		addInvBtn.setLabel("ADD Invoice");
		row1invoice.appendCellChild(addInvBtn, 8);
		addInvBtn.addActionListener(this);
		addInvBtn.setStyle("font-weight: bold");

		row1invoice.setVisible(false);

		// ================= po, pi, lc
		row1Ref = rows.newRow();
		row1Ref.setStyle("border-width:0.1px;background:#d7ecff");

		OrderRefField.setRows(1);
		OrderRefField.setMold("select");
		KeyNamePair[] OrderRefFieldKeyNamePair = getOrderRef();

		for (int i = 0; i < OrderRefFieldKeyNamePair.length; i++) {
			OrderRefField.appendItem(OrderRefFieldKeyNamePair[i].getName(), OrderRefFieldKeyNamePair[i]);
		}
		OrderRefField.addEventListener(Events.ON_SELECT, this);
		row1Ref.appendCellChild(OrderRefLabel, 1);
		row1Ref.appendCellChild(OrderRefField, 3);
		// OrderRefField.setEnabled(false);
		ZKUpdateUtil.setWidth(OrderRefField, "100%");
		OrderRefLabel.setStyle("font-weight: bold");

		PIRefField.setRows(1);
		PIRefField.setMold("select");
		KeyNamePair[] PIRefFieldKeyNamePair = getPIRef();

		for (int i = 0; i < PIRefFieldKeyNamePair.length; i++) {
			PIRefField.appendItem(PIRefFieldKeyNamePair[i].getName(), PIRefFieldKeyNamePair[i]);
		}
		PIRefField.addEventListener(Events.ON_SELECT, this);
		row1Ref.appendCellChild(PIRefLabel, 1);
		row1Ref.appendCellChild(PIRefField, 3);
		// PIRefField.setEnabled(false);
		ZKUpdateUtil.setWidth(PIRefField, "100%");
		PIRefLabel.setStyle("font-weight: bold");

		LCRefField.setRows(1);
		LCRefField.setMold("select");
		KeyNamePair[] LCRefFieldKeyNamePair = getLCRef();

		for (int i = 0; i < LCRefFieldKeyNamePair.length; i++) {
			LCRefField.appendItem(LCRefFieldKeyNamePair[i].getName(), LCRefFieldKeyNamePair[i]);
		}
		LCRefField.addEventListener(Events.ON_SELECT, this);
		row1Ref.appendCellChild(LCRefLabel, 1);
		row1Ref.appendCellChild(LCRefField, 6);
		// LCRefField.setEnabled(false);
		ZKUpdateUtil.setWidth(LCRefField, "70%");
		LCRefLabel.setStyle("font-weight: bold");

		row1Ref.setVisible(false);
		// end

		row1charge = rows.newRow();
		row1charge.setStyle("border-width:0.1px;background:#f0f8ff");

		row1charge.appendCellChild(chargeLabel, 1);
		chargeField.setRows(1);
		chargeField.setMold("select");
		KeyNamePair[] chargeFieldKeyNamePair = getAdvCharge();

		for (int i = 0; i < chargeFieldKeyNamePair.length; i++) {
			chargeField.appendItem(chargeFieldKeyNamePair[i].getName(), chargeFieldKeyNamePair[i]);
		}
		chargeField.addEventListener(Events.ON_SELECT, this);
		row1charge.appendCellChild(chargeField, 6);
		chargeField.setEnabled(false);
		chargeField.setStyle("width:500px");
		chargeLabel.setStyle("font-weight: bold");

		row1charge.appendCellChild(invPayAmtLabel, 1);
		row1charge.appendCellChild(invPayAmtField.getComponent(), 7);
		invPayAmtField.addValueChangeListener(this);
		invPayAmtLabel.setStyle("font-weight: bold");

		row1charge.setVisible(false);

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#d7ecff");

		descLabel.setValue("Remarks*");
		descField = new Textbox();
		descField.setValue("");
		descField.setMultiline(true);
		row1.appendCellChild(descLabel, 1);
		descField.setStyle("width:100%;");
		row1.appendCellChild(descField, 14);
		descLabel.setStyle("font-weight: bold;");

		confirmPanel.setEnabled("Ok", true);

	} // createSelectionPanel

	private KeyNamePair[] getLCRef() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select c.T_LetterOfCredit_ID,c.lcno " + " from T_LetterOfCredit c " + " where  c.ad_client_id="
				+ AD_Client_ID
				// +" and docstatus in ('CO','CL') "
				+ " and isActive='Y' " + " order by c.lcno ";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getOrderRef() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select c.C_Order_ID,c.documentno " + " from C_Order c " + " where  c.ad_client_id="
				+ AD_Client_ID + " and C_Bpartner_ID = " + m_C_BPartner_ID
				+ " and docstatus in ('CO','CL') and isActive='Y' " + " order by c.documentno ";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getPIRef() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select c.T_ProformaInvoice_ID,c.pi_no " + " from T_ProformaInvoice c "
				+ " where  c.ad_client_id=" + AD_Client_ID
				// +" and docstatus in ('CO','CL') "
				+ " and isActive='Y' " + " order by c.pi_no ";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getUnpaidInv() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select inv.C_Invoice_ID ,inv.DocumentNo " + " from C_Invoice inv " + " where inv.ad_client_id="
				+ AD_Client_ID + " and inv.C_BPartner_ID=" + m_C_BPartner_ID + " and inv.AD_Org_ID =" + AD_Org_ID
				// + " and inv.C_DocType_ID ="+APinv_C_DocType_ID
				+ " and inv.IsPaid='N' and inv.IsSoTrx= 'Y' " + " and inv.DocStatus ='CO' "
				+ " order by inv.DocumentNo ";

		return DB.getKeyNamePairs(sql, true);
	}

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
		String extq = "";
		if (ad_ref_List_ID > 0) {
			MRefList ref = new MRefList(Env.getCtx(), ad_ref_List_ID, null);
			if (ref.getName().toLowerCase().equals("cash")) {
				extq = extq + " and b.isCash ='Y' ";
			} else {
				extq = extq + " and b.isCash ='N' ";
			}
		}

		String sql = " Select C_BankAccount_ID,b.name||'-'||accountno as bankAcc from C_BankAccount ba "
				+ " join C_Bank b on (b.C_Bank_ID=ba.C_Bank_ID) " + " where ba.ad_client_id=" + AD_Client_ID
				+ " and ba.AD_Org_ID=" + AD_Org_ID + extq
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

	private KeyNamePair[] getChequeBook(int Bank_Account_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select ls.T_ChequeBook_ID, ls.name " + " from T_ChequeBook ls "
				+ "  where  ls.isactive ='Y' and ls.C_BankAccount_ID = " + Bank_Account_ID + " order by ls.name ";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getChequeBookPages(int ChequeBook_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select ls.T_ChequeBookPages_ID, ls.name " + " from T_ChequeBookPages ls "
				+ "  where  ls.isactive ='Y'  and T_ChequeBook_ID = " + ChequeBook_ID + " and isPaid ='N' "
				+ " order by ls.name ";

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

		String sql = " Select b.C_Bank_ID,b.name " + " from C_Bank b  " + " where b.ad_client_id=" + AD_Client_ID // +"
																													// and
																													// b.AD_Org_ID="+AD_Org_ID
				+ " and b.isActive='Y' " + " order by b.name  ";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getDocType() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_DocType_ID,name from C_DocType "
				// + " where docbasetype in ('APP','ARR') and ad_client_id="+AD_Client_ID
				+ " where name ='AR Receipt' "
				// + " docbasetype in ('APP') "
				+ " and ad_client_id=" + AD_Client_ID + " order by name ";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getBPGroup() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "" + " Select C_BP_Group_ID,name from " + " C_BP_Group  " + " WHERE isActive='Y' and AD_Client_ID="
				+ AD_Client_ID + " " + " order by name";
		return DB.getKeyNamePairs(sql, true);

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

		Caption c1 = new Caption("Payment");
		grpSelectionPanel.appendChild(c1);
		form.appendChild(grpSelectionPanel);

		Caption title2 = new Caption("Invoice");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:39%; width:99%;left:0%;position:absolute; overflow:auto");
		// grptotalPanel.setVisible(false);
		form.appendChild(grptotalPanel);
		grptotalPanel.setVisible(false);

		grpTotal.setStyle("height:8%;overflow:auto;left:0%;position:absolute;width:99%;top:85%;");
		form.appendChild(grpTotal);
		grpTotal.setVisible(false);

		confirmPanel.setStyle("height:30px; width:12.5%;top:93%; position:absolute; right:2%;overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);

	} // createMainPanel

	public void addInvoice() {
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
		invLabelList.clear();
		totalAmt = Env.ZERO;

		Caption title2 = new Caption("Invoice");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:96%; width:98%");
		summaryListPanel.appendChild(grptotalPanelLayout);
		productColRow = productRows.newRow();

		Label t = new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		// productColRow.appendChild(allSelectField);
		// allSelectField.addActionListener(this);

		t = new Label("Invoice No");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 1);

		t = new Label("Invoice Date");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 1);

		t = new Label("Business Partner");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 2);

		t = new Label("Sales Rep");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 1);

		t = new Label("Invoice Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 1);

		t = new Label("Unallocated Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 1);

		t = new Label("Pay Amount"); // Paid Amount
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 1);

		t = new Label("Over/Under Payment");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 1);

		t = new Label("Writeoff Amount");
		t.setStyle("font-weight:bold;color:blue");
		// productColRow.appendCellChild(t, 1);

		if (TotalRows != null) {
			TotalRows.getChildren().clear();
		}
		if (TotalRow != null) {
			TotalRow.getChildren().clear();
		}
		if (TotalListPanel != null) {
			TotalListPanel.getChildren().clear();
		}
		grpTotal.getChildren().clear();
		grpTotal.appendChild(TotalListPanel);
		TotalListPanel.appendChild(TotalLayout);
		TotalRow = TotalRows.newRow();
		TotalLabel.setStyle("font-weight: bold");
		TotalRow.appendCellChild(TotalLabel.rightAlign(), 5);
		TotalRow.appendCellChild(TotalinvoiceamtField.rightAlign(), 1);
		TotalRow.appendCellChild(TotalunallocField.rightAlign(), 1);
		TotalRow.appendCellChild(TotalpayField.rightAlign(), 1);
		TotalRow.appendCellChild(TotalunderamtField.rightAlign(), 1);

		TotalinvoiceamtField.setStyle("font-weight: bold");
		TotalunallocField.setStyle("font-weight: bold");
		TotalpayField.setStyle("font-weight: bold");
		TotalunderamtField.setStyle("font-weight: bold");
	}

	private void addInvoiceLine(int C_Invoice_ID) {
		productColRow = productRows.newRow();

		cb = new Checkbox();
		cb.setSelected(true);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		// productColRow.appendChild(cb);

		Vector line = new Vector();

		MInvoice inv = new MInvoice(Env.getCtx(), C_Invoice_ID, null);
		MUser usr = new MUser(Env.getCtx(), inv.getSalesRep_ID(), null);

		MBPartner bp = new MBPartner(Env.getCtx(), inv.getC_BPartner_ID(), null);

		String aa = "";
		Label ordrLabel = new Label(inv.getDocumentNo());
		productColRow.appendCellChild(ordrLabel, 1);
		ordrLabel.addEventListener(Events.ON_CLICK, this);
		ordrLabel.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color:blue");
		invLabelList.add(ordrLabel);
		// aa=String.valueOf(inv.getDocumentNo());
		// productColRow.appendCellChild(new Label(aa),1);

		DateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
		String text = dateFormat.format(inv.getDateAcct());
		aa = text; // ""+inv.getDateAcct();
		productColRow.appendCellChild(new Label(aa), 1);

		aa = String.valueOf(bp.getValue() + "-" + bp.getName());
		productColRow.appendCellChild(new Label(aa), 2);

		aa = String.valueOf(usr.getName());
		if (usr.getC_BPartner_ID() > 0) {
			MBPartner userBp = new MBPartner(Env.getCtx(), usr.getC_BPartner_ID(), null);
			aa = String.valueOf(userBp.getName());
		} else {
			aa = String.valueOf(usr.getName());
		}
		productColRow.appendCellChild(new Label(aa), 1);

		aa = "" + df.format(inv.getGrandTotal());
		// inv.getGrandTotal().setScale(2, BigDecimal.ROUND_HALF_UP);
		productColRow.appendCellChild(new Label(aa).rightAlign(), 1);

		BigDecimal unallocatedAmt = inv.getGrandTotal().subtract(getUnAllocatedAmount(C_Invoice_ID));
		aa = "" + df.format(unallocatedAmt);
		productColRow.appendCellChild(new Label(aa).rightAlign(), 1);
		// productColRow.appendCellChild(new Label("" + unallocatedAmt.setScale(2,
		// BigDecimal.ROUND_HALF_UP)), 1);

		invPayamt = unallocatedAmt;
		WNumberEditor paidAmt = new WNumberEditor("paidAmt", false, false, true, DisplayType.Quantity, "");
		// paidAmt.setReadWrite(false);
		paidAmt.setValue(invPayamt);
		paidAmt.addValueChangeListener(this);
		productColRow.appendCellChild(paidAmt.getComponent(), 1);

		WNumberEditor overUnderPayment = new WNumberEditor("overUnderPayment", false, false, true, DisplayType.Quantity,
				"");
		overUnderPayment.setReadWrite(false);
		overUnderPayment.setValue(Env.ZERO);
		overUnderPayment.addValueChangeListener(this);
		productColRow.appendCellChild(overUnderPayment.getComponent(), 1);

		WNumberEditor writeOffAmt = new WNumberEditor("writeOffAmt", false, false, true, DisplayType.Quantity, "");
		// writeOffAmt.setReadWrite(false);
		writeOffAmt.setValue(Env.ZERO);
		writeOffAmt.addValueChangeListener(this);
		// productColRow.appendCellChild(writeOffAmt.getComponent(), 1);

		BigDecimal overUnderPayAmt = unallocatedAmt.subtract(invPayamt);
		overUnderPayment.setValue(overUnderPayAmt);

		line.add(C_Invoice_ID);
		line.add(paidAmt);
		line.add(writeOffAmt);
		line.add(overUnderPayment);

		invList.add(line);
		invIDList.add(C_Invoice_ID);

		BigDecimal payAmt = Env.ZERO;
		if (payAmtField.getValue() != null)
			payAmt = (BigDecimal) payAmtField.getValue();

		payAmtField.setValue(invPayamt.add(payAmt));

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

	private ArrayList getAllInvList() {
		ArrayList data1 = new ArrayList();

		String sql = " Select distinct inv.C_invoice_ID,dateinvoiced" + " from 	C_invoice inv"
				+ " join C_InvoiceLine invl on (invl.C_Invoice_ID=inv.C_Invoice_ID)" + " where invl.C_Charge_ID="
				+ C_Charge_ID + " and inv.docstatus in ('CO','CL') and inv.isSotrx='Y' and inv.isPaid='N'"
				+ " and inv.AD_Org_ID in " + " (WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS ( "
				+ " SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id = " + AD_Org_ID + " UNION "
				+ " SELECT org.ad_org_id, org.parent_org_id " + " FROM included_ad_orginfo orgr, ad_orginfo org "
				+ " WHERE orgr.ad_org_id = org.parent_org_id) " + " SELECT ad_org_id " + " FROM included_ad_orginfo) ";

		if (C_Activity_ID > 0) {
			sql = sql + " and inv.C_Activity_ID = " + C_Activity_ID + " order by dateinvoiced ";
		} else {
			sql = sql + " order by dateinvoiced ";
		}

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while (rs.next()) {
				data1.add(rs.getInt(1));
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

		/*
		 * if (source == bankAccField){
		 * 
		 * ListItem listItembankAcc = bankAccField.getSelectedItem(); Object
		 * bankAccFieldvalue =null; KeyNamePair bankAccFieldvalueKeyNamePair = null;
		 * C_Bank_Account_ID=0;
		 * 
		 * if (listItembankAcc != null) { bankAccFieldvalueKeyNamePair =
		 * (KeyNamePair)listItembankAcc.getValue(); bankAccFieldvalue=
		 * bankAccFieldvalueKeyNamePair.getKey(); C_Bank_Account_ID=Integer.valueOf(
		 * bankAccFieldvalue+"").intValue(); } //===============branch
		 * BranchNameLabel.setValue(""); if(C_Bank_Account_ID >0) { MBankAccount ba =
		 * MBankAccount.get(Env.getCtx(), C_Bank_Account_ID); if(ba.getBBAN() != null) {
		 * BranchNameLabel.setValue(""+ba.getBBAN()); } } }//===========for attachement
		 * else
		 */
		if (source == isInvoice) {

			if (isAdvPay.isSelected()) {
				isInvoice.setSelected(false);
				FDialog.error(m_WindowNo, form, "Error", "Advanced Payment Selected");
				return;
			}
			if (isSelectionSelected(source)) {
				// row1invoice.setVisible(true);
				invField.setEnabled(isSelectionSelected(source));
				addInvoice();
			} else {
				// row1invoice.setVisible(false);
				C_Invoice_ID = 0;
				// invField.setValue("");
				invList.clear();
				invField.setEnabled(isSelectionSelected(source));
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
			}
			grptotalPanel.setVisible(isSelectionSelected(source));
			grpTotal.setVisible(isSelectionSelected(source));
			row1invoice.setVisible(isSelectionSelected(source));
			invPayAmtField.setReadWrite(!isSelectionSelected(source));
			addtotal();
			// grptotalPanel.setVisible(true);
		} else if (source == bpgField) {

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

			/*
			 * bpartnerList.removeAllItems(); KeyNamePair[] bpFieldKeyNamePair = getbp();
			 * 
			 * for (int i = 0; i < bpFieldKeyNamePair.length; i++) {
			 * bpartnerList.appendItem(bpFieldKeyNamePair[i].getName(),
			 * bpFieldKeyNamePair[i]); }
			 */
			addressField.setValue("");

		} else if (source == OrderRefField) {

			ListItem listItembankAcc = OrderRefField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			order_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				order_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}
		} else if (source == PIRefField) {

			ListItem listItembankAcc = PIRefField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			piref_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				piref_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}
		} else if (source == LCRefField) {

			ListItem listItembankAcc = LCRefField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			LCRef_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				LCRef_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}
		} else if (source == chequeBookField) {
			chequeno = "";
			ListItem listItembankAcc = chequeBookField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			T_ChequeBook_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				T_ChequeBook_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}
			T_ChequeBookPages_ID = 0;
			chequeBookPagesField.removeAllItems();
			KeyNamePair[] CBPPair = getChequeBookPages(T_ChequeBook_ID);
			for (int i = 0; i < CBPPair.length; i++) {
				chequeBookPagesField.appendItem(CBPPair[i].getName(), CBPPair[i]);
			}
		} else if (source == chequeBookPagesField) {
			chequeno = "";
			ListItem listItembankAcc = chequeBookPagesField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			T_ChequeBookPages_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				T_ChequeBookPages_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
				chequeno = bankAccFieldvalueKeyNamePair.getName();
			}

		} else if (source == isAdvPay) {
			if (isInvoice.isSelected()) {
				isAdvPay.setSelected(false);
				FDialog.error(m_WindowNo, form, "Error", "Payment with Invoice Selected");
				return;
			}
			chargeField.setEnabled(isSelectionSelected(source));
			row1charge.setVisible(isSelectionSelected(source));
			grptotalPanel.setVisible(isSelectionSelected(isInvoice));
			grpTotal.setVisible(isSelectionSelected(isInvoice));
			row1invoice.setVisible(isSelectionSelected(isInvoice));
			row1Ref.setVisible(isSelectionSelected(source));
			C_Invoice_ID = 0;
			// invField.setValue("");
			invField.setEnabled(false);
			invList.clear();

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
			addtotal();
			// grptotalPanel.setVisible(false);
		} else if (source == chargeField) {

			ListItem listItemCharge = chargeField.getSelectedItem();
			Object ChargeFieldvalue = null;
			KeyNamePair ChargeFieldvalueKeyNamePair = null;
			adv_C_Charge_ID = 0;

			if (listItemCharge != null) {
				ChargeFieldvalueKeyNamePair = (KeyNamePair) listItemCharge.getValue();
				ChargeFieldvalue = ChargeFieldvalueKeyNamePair.getKey();
				adv_C_Charge_ID = Integer.valueOf(ChargeFieldvalue + "").intValue();
			}
		} else if (source == searchDocTypeField) {
			C_DocType_ID = 0;
			ListItem listitemproduct = searchDocTypeField.getSelectedItem();
			Object productFieldvalue = null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null) {
				productFieldKeyNamePair = (KeyNamePair) listitemproduct.getValue();
				productFieldvalue = productFieldKeyNamePair.getKey();
				C_DocType_ID = Integer.valueOf(productFieldvalue + "").intValue();
			}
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

			addressField.setValue("");
		}
		/*
		 * else if (source ==bpartnerList) { ListItem listItemregion =
		 * bpartnerList.getSelectedItem(); Object regionFieldvalue =null; KeyNamePair
		 * regionFieldvalueKeyNamePair = null; m_C_BPartner_ID=0; String vehicleName="";
		 * 
		 * if (listItemregion != null) { regionFieldvalueKeyNamePair =
		 * (KeyNamePair)listItemregion.getValue(); regionFieldvalue=
		 * regionFieldvalueKeyNamePair.getKey(); m_C_BPartner_ID=Integer.valueOf(
		 * regionFieldvalue+"").intValue();
		 * 
		 * } C_Invoice_ID=0; invField.removeAllItems(); KeyNamePair[]
		 * invFieldKeyNamePair = getUnpaidInv(); for (int i = 0; i <
		 * invFieldKeyNamePair.length; i++) {
		 * invField.appendItem(invFieldKeyNamePair[i].getName(),
		 * invFieldKeyNamePair[i]); } //=========get address addressField.setValue("");
		 * String address=""; PreparedStatement pstmt = null; ResultSet rs = null;
		 * String sql =""; try { sql =
		 * ("select cbl.C_BPartner_Location_ID,address1 from C_Location " +
		 * " join C_BPartner_Location cbl on cbl.C_Location_ID=C_Location.C_Location_Id "
		 * + " join C_BPartner cb on cb.C_BPartner_ID=cbl.C_BPartner_ID " +
		 * " where cb.C_BPartner_ID=" +m_C_BPartner_ID+ //" and isshipto='Y'"+ " ");
		 * //System.out.println("sql"+sql); pstmt = DB.prepareStatement(sql.toString(),
		 * null); rs = pstmt.executeQuery(); while (rs.next()) { address
		 * =rs.getString(2);
		 * 
		 * } rs.close(); pstmt.close(); } catch (SQLException e2) {
		 * log.log(Level.SEVERE, sql.toString(), e2); } if(address !=null) {
		 * 
		 * addressField.setValue(address); } }
		 */
		else if (e instanceof UploadEvent) {
			UploadEvent ue = (UploadEvent) e;
			processUploadMedia(ue.getMedia());

		}
		// end
		else if (source == instrumentField) {
			ListItem listItembankAcc = instrumentField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			ad_ref_List_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				ad_ref_List_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}

			C_Bank_Account_ID = 0;
			bankAcctSearch.setValue(null);
			if (ad_ref_List_ID > 0) {
				MRefList ref = new MRefList(Env.getCtx(), ad_ref_List_ID, null);
				if (ref.getName().toLowerCase().equals("cash")) {
					Env.setContext(Env.getCtx(), form.getWindowNo(), "isCash", "'Y'");
				} else {
					Env.setContext(Env.getCtx(), form.getWindowNo(), "isCash", "'N'");
				}
				chequeBookField.removeAllItems();
				chequeBookPagesField.removeAllItems();
				T_ChequeBook_ID = 0;
				T_ChequeBookPages_ID = 0;
				if (ref.getName().toLowerCase().equals("cheque")) {
					chequeBookField.setEnabled(true);
					chequeBookPagesField.setEnabled(true);
				}
			} else {
				Env.setContext(Env.getCtx(), form.getWindowNo(), "isCash", "'N'");
			}
			bankAcctSearch.actionRefresh();
			/*
			 * KeyNamePair[] bankAccFieldKeyNamePair = getBankAcc(); C_Bank_Account_ID=0;
			 * bankAccField.removeAllItems(); for (int i = 0; i <
			 * bankAccFieldKeyNamePair.length; i++) {
			 * bankAccField.appendItem(bankAccFieldKeyNamePair[i].getName(),
			 * bankAccFieldKeyNamePair[i]); }
			 */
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

		} else if (source == billNoField) {
			invField.setFocus(true);
		} else if (source == addInvBtn) {

			if (C_Invoice_ID > 0) {
				// FDialog.error(m_WindowNo, "Invoice already Entered");
				// return;
			}
			// C_Invoice_ID = 0;

			if (C_Invoice_ID <= 0) {
				return;
			}
			StringBuffer sql = new StringBuffer("");
			int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
			String sqlExt1 = "";

			/*
			 * sql = new StringBuffer(""); sql.append("select C_Invoice_ID from C_Invoice "
			 * + " Where AD_Client_ID= " +AD_Client_ID+ " AND AD_Org_ID = "+AD_Org_ID+
			 * " AND  documentno = '"+invNo+"' and docstatus in ('CO','CL')" );
			 * 
			 * log.fine("InvSQL=" + sql.toString()); Boolean conf=false; try {
			 * PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			 * ResultSet rs = pstmt.executeQuery(); if (rs.next()) {
			 * C_Invoice_ID=rs.getInt(1); } rs.close(); pstmt.close(); } catch (SQLException
			 * ex) { log.log(Level.SEVERE, sql.toString(), ex); }
			 * 
			 * if(C_Invoice_ID <= 0){ FDialog.error(m_WindowNo,
			 * "No Completed/Closed Invoice Found for this documentno : "+invNo);
			 * C_Invoice_ID=0; invPayamt = Env.ZERO; invField.setValue(""); return; }
			 */
			if (C_Invoice_ID > 0) {

				MInvoice inv = new MInvoice(Env.getCtx(), C_Invoice_ID, null);
				int invOrg_id = invOrgCheckWithGivenOrg(C_Invoice_ID);
				MUser usr = new MUser(Env.getCtx(), inv.getSalesRep_ID(), null);

				if (invOrg_id <= 0) {
					MOrg org = new MOrg(Env.getCtx(), inv.getAD_Org_ID(), null);
					FDialog.error(m_WindowNo,
							"Selected Invoice Org is not matched with given Org or it's child org.</br> Invoice Org : "
									+ org.getName());
					invField.setValue(null);
					invField.setValue("");
					C_Invoice_ID = 0;
					invPayamt = Env.ZERO;
					return;
				}
				if (C_DocType_ID <= 0) {
					FDialog.error(m_WindowNo, "Please Select Document Type.");
					invField.setValue(null);
					invField.setValue("");
					C_Invoice_ID = 0;
					invPayamt = Env.ZERO;
					return;
				}

				MDocType doc = new MDocType(Env.getCtx(), C_DocType_ID, null);

				if (inv.isPaid() == true) {
					FDialog.error(m_WindowNo, "Entered invoice is already paid.");
					invField.setValue(null);
					invField.setValue("");
					C_Invoice_ID = 0;
					invPayamt = Env.ZERO;
					return;
				}
				if (doc.getDocBaseType().equals("ARR") && inv.isSOTrx() == false) {
					/*
					 * FDialog.error(m_WindowNo, "Please enter sales invoice.");
					 * invField.setValue(null); invField.setValue(""); C_Invoice_ID=0; invPayamt =
					 * Env.ZERO; return;
					 */
				}
				if (doc.getDocBaseType().equals("APP") && inv.isSOTrx() == true) {
					FDialog.error(m_WindowNo, "Please enter purchase invoice.");
					invField.setValue(null);
					invField.setValue("");
					C_Invoice_ID = 0;
					invPayamt = Env.ZERO;
					return;
				}

				invTotalField.setValue("" + inv.getGrandTotal().setScale(2, BigDecimal.ROUND_HALF_UP));
				BigDecimal unallocatedAmt = inv.getGrandTotal().subtract(getUnAllocatedAmount(C_Invoice_ID));
				unpaid_invTotalField.setValue("" + unallocatedAmt.setScale(2, BigDecimal.ROUND_HALF_UP));

				if (usr.getC_BPartner_ID() > 0) {
					MBPartner userBp = new MBPartner(Env.getCtx(), usr.getC_BPartner_ID(), null);
					salesRepField.setValue("" + userBp.getName());
				} else {
					salesRepField.setValue("" + usr.getName());
				}
				if (inv.getC_Order_ID() > 0) {
					MOrder ordr = new MOrder(Env.getCtx(), inv.getC_Order_ID(), null);
					int loginWarehouse_ID = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");

					/*
					 * if(loginWarehouse_ID != ordr.getM_Warehouse_ID()){ FDialog.error(m_WindowNo,
					 * "Entered Invoice depot and login depot should be same.");
					 * invField.setValue(null); invField.setValue(""); salesRepField.setValue("");
					 * C_Invoice_ID=0; invPayamt = Env.ZERO; invTotalField.setValue("");
					 * unpaid_invTotalField.setValue(""); return; }
					 */
				} else {
					/*
					 * FDialog.error(m_WindowNo,
					 * "Order not found for entered Invoice [ For depot validation ].");
					 * invField.setValue(null); invField.setValue(""); salesRepField.setValue("");
					 * C_Invoice_ID=0; invPayamt = Env.ZERO; invTotalField.setValue("");
					 * unpaid_invTotalField.setValue(""); return;
					 */

				}

				if (invList != null && invList.size() > 0) {
					if (invIDList.contains(C_Invoice_ID)) {
						FDialog.error(m_WindowNo, "Entered invoice is already added.");
						invField.setValue(null);
						invField.setValue("");
						salesRepField.setValue("");
						C_Invoice_ID = 0;
						invPayamt = Env.ZERO;
						invTotalField.setValue("");
						unpaid_invTotalField.setValue("");
						return;
					}
				}

				BigDecimal Totalinvoiceamt = Env.ZERO;
				BigDecimal Totalunalloc = Env.ZERO;
				BigDecimal Totalpay = Env.ZERO;
				BigDecimal Totalunderamt = Env.ZERO;

				for (int i = 0; i < invList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						// is_selected=true;
						Vector line = (Vector) invList.get(i);
						int invID = (Integer) line.get(0);

						MInvoice inv2 = new MInvoice(Env.getCtx(), invID, null);

						if (m_C_BPartner_ID != inv2.getC_BPartner_ID()) {
							FDialog.error(m_WindowNo,
									"Invoice selected with different BP Invoice No : " + inv.getDocumentNo());
							invField.setValue(null);
							invField.setValue("");
							salesRepField.setValue("");
							C_Invoice_ID = 0;
							invPayamt = Env.ZERO;
							invTotalField.setValue("");
							unpaid_invTotalField.setValue("");
							return;
						}

					}
				}

			}
			invPayamt = Env.ZERO;
			invPayAmtField.getComponent().getDecimalbox().setFocus(true);
			// addInvoice();
			addInvoiceLine(C_Invoice_ID);
			invField.setValue(null);
			C_Invoice_ID = 0;

			addtotal();

		} else if (source == invField) {
			if (C_Invoice_ID > 0) {
				// FDialog.error(m_WindowNo, "Invoice already Entered");
				// return;
			}
			C_Invoice_ID = 0;
			ListItem listItembankAcc = invField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				C_Invoice_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}

			/*
			 * String invNo =(String)invField.getValue(); if(invNo == null ||
			 * invNo.equals("")) return;
			 */
			if (C_Invoice_ID <= 0) {
				return;
			}
			StringBuffer sql = new StringBuffer("");
			int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
			String sqlExt1 = "";

			/*
			 * sql = new StringBuffer(""); sql.append("select C_Invoice_ID from C_Invoice "
			 * + " Where AD_Client_ID= " +AD_Client_ID+ " AND AD_Org_ID = "+AD_Org_ID+
			 * " AND  documentno = '"+invNo+"' and docstatus in ('CO','CL')" );
			 * 
			 * log.fine("InvSQL=" + sql.toString()); Boolean conf=false; try {
			 * PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			 * ResultSet rs = pstmt.executeQuery(); if (rs.next()) {
			 * C_Invoice_ID=rs.getInt(1); } rs.close(); pstmt.close(); } catch (SQLException
			 * ex) { log.log(Level.SEVERE, sql.toString(), ex); }
			 * 
			 * if(C_Invoice_ID <= 0){ FDialog.error(m_WindowNo,
			 * "No Completed/Closed Invoice Found for this documentno : "+invNo);
			 * C_Invoice_ID=0; invPayamt = Env.ZERO; invField.setValue(""); return; }
			 */
			if (C_Invoice_ID > 0) {

				MInvoice inv = new MInvoice(Env.getCtx(), C_Invoice_ID, null);
				int invOrg_id = invOrgCheckWithGivenOrg(C_Invoice_ID);
				MUser usr = new MUser(Env.getCtx(), inv.getSalesRep_ID(), null);

				if (invOrg_id <= 0) {
					MOrg org = new MOrg(Env.getCtx(), inv.getAD_Org_ID(), null);
					FDialog.error(m_WindowNo,
							"Selected Invoice Org is not matched with given Org or it's child org.</br> Invoice Org : "
									+ org.getName());
					invField.setValue(null);
					invField.setValue("");
					C_Invoice_ID = 0;
					invPayamt = Env.ZERO;
					return;
				}
				if (C_DocType_ID <= 0) {
					FDialog.error(m_WindowNo, "Please Select Document Type.");
					invField.setValue(null);
					invField.setValue("");
					C_Invoice_ID = 0;
					invPayamt = Env.ZERO;
					return;
				}

				MDocType doc = new MDocType(Env.getCtx(), C_DocType_ID, null);

				if (inv.isPaid() == true) {
					FDialog.error(m_WindowNo, "Entered invoice is already paid.");
					invField.setValue(null);
					invField.setValue("");
					C_Invoice_ID = 0;
					invPayamt = Env.ZERO;
					return;
				}
				if (doc.getDocBaseType().equals("ARR") && inv.isSOTrx() == false) {
					FDialog.error(m_WindowNo, "Please enter sales invoice.");
					invField.setValue(null);
					invField.setValue("");
					C_Invoice_ID = 0;
					invPayamt = Env.ZERO;
					return;

				}
				if (doc.getDocBaseType().equals("APP") && inv.isSOTrx() == true) {
					FDialog.error(m_WindowNo, "Please enter purchase invoice.");
					invField.setValue(null);
					invField.setValue("");
					C_Invoice_ID = 0;
					invPayamt = Env.ZERO;
					return;
				}

				invTotalField.setValue("" + inv.getGrandTotal().setScale(2, BigDecimal.ROUND_HALF_UP));
				BigDecimal unallocatedAmt = inv.getGrandTotal().subtract(getUnAllocatedAmount(C_Invoice_ID));
				unpaid_invTotalField.setValue("" + unallocatedAmt.setScale(2, BigDecimal.ROUND_HALF_UP));

				if (usr.getC_BPartner_ID() > 0) {
					MBPartner userBp = new MBPartner(Env.getCtx(), usr.getC_BPartner_ID(), null);
					salesRepField.setValue("" + userBp.getName());
				} else {
					salesRepField.setValue("" + usr.getName());
				}
				if (inv.getC_Order_ID() > 0) {
					MOrder ordr = new MOrder(Env.getCtx(), inv.getC_Order_ID(), null);
					int loginWarehouse_ID = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");

					/*
					 * if(loginWarehouse_ID != ordr.getM_Warehouse_ID()){ FDialog.error(m_WindowNo,
					 * "Entered Invoice depot and login depot should be same.");
					 * invField.setValue(null); invField.setValue(""); salesRepField.setValue("");
					 * C_Invoice_ID=0; invPayamt = Env.ZERO; invTotalField.setValue("");
					 * unpaid_invTotalField.setValue(""); return; }
					 */
				} else {
					/*
					 * FDialog.error(m_WindowNo,
					 * "Order not found for entered Invoice [ For depot validation ].");
					 * invField.setValue(null); invField.setValue(""); salesRepField.setValue("");
					 * C_Invoice_ID=0; invPayamt = Env.ZERO; invTotalField.setValue("");
					 * unpaid_invTotalField.setValue(""); return;
					 */

				}

				if (invList != null && invList.size() > 0) {
					if (invIDList.contains(C_Invoice_ID)) {
						FDialog.error(m_WindowNo, "Entered invoice is already added.");
						invField.setValue(null);
						invField.setValue("");
						salesRepField.setValue("");
						C_Invoice_ID = 0;
						invPayamt = Env.ZERO;
						invTotalField.setValue("");
						unpaid_invTotalField.setValue("");
						return;
					}
				}

			}
			invPayamt = Env.ZERO;
			invPayAmtField.getComponent().getDecimalbox().setFocus(true);
			// addInvoice();
			// addInvoiceLine(C_Invoice_ID);
		}
		if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			// need to de-select the others in group
			//////////////////////////////// my enable okk
			enableOK();

		} // JCheckBox or JRadioButton
		else if (source instanceof Label) {

			if (invLabelList.contains(source)) {

				int i = invLabelList.indexOf(source);
				int C_Inv_ID = (Integer) invIDList.get(i);

				Label ordrLabel = (Label) invLabelList.get(i);

				if (source == ordrLabel) {
					if (C_Inv_ID > 0) {
						ArrayList lineMap = new ArrayList();

						WInvLineListView ss = new WInvLineListView(m_WindowNo, C_Inv_ID, lineMap);
						ss.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

							@Override
							public void onEvent(Event event) throws Exception {

							}
						});
					}
				}
			}
		}

		if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			payment_isCheck();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		}

	}

	private void addtotal() {
		BigDecimal Totalinvoiceamt = Env.ZERO;
		BigDecimal Totalunalloc = Env.ZERO;
		BigDecimal Totalpay = Env.ZERO;
		BigDecimal Totalunderamt = Env.ZERO;

		for (int i = 0; i < invList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				// is_selected=true;
				Vector line = (Vector) invList.get(i);
				int invID = (Integer) line.get(0);

				MInvoice inv2 = new MInvoice(Env.getCtx(), invID, null);

				// =============================
				WNumberEditor payAmt = (WNumberEditor) line.get(1);
				WNumberEditor writeAmt = (WNumberEditor) line.get(2);
				BigDecimal payamt = (BigDecimal) payAmt.getValue();
				BigDecimal writeOffAmt = (BigDecimal) writeAmt.getValue();
				BigDecimal totalPayAmt = payamt.add(writeOffAmt);

				BigDecimal unallocatedAmt2 = inv2.getGrandTotal().subtract(getUnAllocatedAmount(invID));
				BigDecimal overUnderPayAmt = unallocatedAmt2.subtract(totalPayAmt);

				Totalinvoiceamt = Totalinvoiceamt.add(inv2.getGrandTotal());
				Totalunalloc = Totalunalloc.add(unallocatedAmt2);
				Totalpay = Totalpay.add(payamt);
				Totalunderamt = Totalunderamt.add(overUnderPayAmt);

				// ============================

			}
		}
		// ==================================
		TotalinvoiceamtField.setValue(df.format(Totalinvoiceamt));
		TotalunallocField.setValue(df.format(Totalunalloc));
		TotalpayField.setValue(df.format(Totalpay));
		TotalunderamtField.setValue(df.format(Totalunderamt));
		// ===================================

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

			if (AD_Org_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Organization.");
				return;
			}
			if (C_DocType_ID == 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Document Type.");
				return;
			}
			if (C_Bank_Account_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Bank Account.");
				return;
			}
			String branch = branchField.getValue() + "";
			if (branch != null && !branch.isEmpty() && !branch.isBlank()) {

			} else {
				// FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Branch.");
				// return;
			}
			if (C_bank_ID <= 0) {
				// FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Bank .");
				// return;
			}
			if (trxDateField.getValue() == null) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Payment Date .");
				return;
			}

			Timestamp DateAcct = (Timestamp) trxDateField.getValue();
			String isPeriodOpen1 = isPeriodOpen(DateAcct);
			if (isPeriodOpen1 != null && !isPeriodOpen1.equals("")) {
				isPeriodOpen1 = "Period for Payment Date is not opened yet,Can not continue. <br>" + isPeriodOpen1;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen1);
				return;
			}
			if (!isInvoice.isSelected()) {
				if (invPayamt.compareTo(Env.ZERO) <= 0) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "Payment amount must be greater than zero.");
					return;
				}
			}
			if (ad_ref_List_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Select Instrument type .");
				return;
			}
			MRefList ref = new MRefList(Env.getCtx(), ad_ref_List_ID, null);
			if (ref.getName().toLowerCase().equals("cheque") || ref.getName().toLowerCase().equals("check")) {

				Timestamp instruDate = (Timestamp) instrDateField.getValue();
				if (instruDate == null) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "Select Instrument Date.");
					return;
				}
				if (instruDate.before(DateAcct)) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "Instrument Date should be after payment date .");
					return;
				}
			}
			if (ref.getName().toLowerCase().equals("cheque")) {
				if (T_ChequeBookPages_ID <= 0) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "Select Cheque No.");
					return;
				}
			}
			if (m_C_BPartner_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Select Vendor.");
				return;
			}

			String desc = descField.getValue();
			if (desc != null && !desc.isEmpty() && !desc.isBlank()) {
			} else {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Remarks.");
				return;
			}
			MDocType doc = new MDocType(Env.getCtx(), C_DocType_ID, null);
			MBankAccount bc = new MBankAccount(Env.getCtx(), C_Bank_Account_ID, null);

			if (isAdvPay.isSelected()) {
				if (adv_C_Charge_ID <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "Select Charge");
					return;
				}

				if (isInvoice.isSelected()) {
					FDialog.error(m_WindowNo, form, "Error", "Payment with Invoice selected");
					return;
				}
			}
			payTotal = Env.ZERO;
			if (isInvoice.isSelected()) {

				payTotal = Env.ZERO;

				if (invList.size() <= 0) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "No invoice found.");
					return;
				}
				if (C_Invoice_ID <= 0) {
					// FDialog.error(m_WindowNo, form, "FillMandatory", "No invoice found.");
					// return;
				}

				String givenMovementList_msg = "<b><font size=1> Confirm Invoice </font></b>";
				givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>" + "<tr BGCOLOR='#C0C0C0'>"
						+ "<td><font size=1>Bank Account</font></td>" + "<td><font size=1>" + bc.getAccountNo()
						+ "</font></td>" + "<td><font size=1>Documet Type</font></td>" + "<td colspan=2><font size=1>"
						+ doc.getName() + "</font></td>" + "<td><font size=1>Trx Date </font></td>"
						+ "<td><font size=1>" + DateAcct + "</font></td>" + "</tr>";

				givenMovementList_msg = givenMovementList_msg + "<tr BGCOLOR='#339999'>"
						+ "<td ><font size=1>Inv Docno</font></td>" + "<td ><font size=1>Inv Amount</font></td>"
						+ "<td  ><font size=1>Paid Amount</font></td>"
						+ "<td ><font size=1>Writeoff Amount</font></td>";

				BigDecimal grandTotal = Env.ZERO;
				BigDecimal totalwrtOff = Env.ZERO;

				for (int i = 0; i < invList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						// is_selected=true;
						Vector line = (Vector) invList.get(i);
						int invID = (Integer) line.get(0);

						WNumberEditor payAmt = (WNumberEditor) line.get(1);
						WNumberEditor writeAmt = (WNumberEditor) line.get(2);
						BigDecimal payamt = (BigDecimal) payAmt.getValue();
						BigDecimal writeOffAmt = (BigDecimal) writeAmt.getValue();
						grandTotal = grandTotal.add(payamt);
						totalwrtOff = totalwrtOff.add(writeOffAmt);
						MInvoice inv = new MInvoice(Env.getCtx(), invID, null);

						if (m_C_BPartner_ID != inv.getC_BPartner_ID()) {
							FDialog.error(m_WindowNo,
									"Invoice selected with different BP Invoice No : " + inv.getDocumentNo());
							return;
						}
						payTotal = payTotal.add(payamt);
						BigDecimal totalPayAmt = payamt.add(writeOffAmt);

						BigDecimal ununallocatedAmt = inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));

						int invOrg_id = invOrgCheckWithGivenOrg(invID);
						MOrg org = new MOrg(Env.getCtx(), inv.getAD_Org_ID(), null);

						if (invOrg_id <= 0) {
							FDialog.error(m_WindowNo,
									"Invoice Org is not matched with given Org or it's child org.</br> Invoice No : "
											+ inv.getDocumentNo() + "</br> Invoice Org : " + org.getName());
							return;
						}

						if (payamt.compareTo(Env.ZERO) <= 0) {
							FDialog.error(m_WindowNo, form, "Error",
									"Paid amount can not be equal or less than zero for invoice : "
											+ inv.getDocumentNo());
							return;
						}
						/*
						 * if(writeOffAmt.compareTo(Env.ZERO)<0) { FDialog.error(m_WindowNo, this,
						 * "Error",
						 * "Write Off amount can not be less than zero for invoice : "+inv.getDocumentNo
						 * ()); return; }
						 */
						if ((writeOffAmt.abs()).compareTo(Env.ONE) > 0) {
							// FDialog.error(m_WindowNo, form, "Error", "Write Off amount should be less
							// than one for invoice : "+inv.getDocumentNo());
							// return;
						}
						if (totalPayAmt.compareTo(ununallocatedAmt) > 0) {
							// FDialog.error(m_WindowNo, this, "Error", "Sum of Paid amount and Writeoff
							// amount can not be greater than unallocated amount for invoice :
							// "+inv.getDocumentNo());
							// return;
						}
						if (doc.getDocBaseType().equals("APP") && inv.isSOTrx() == true) {
							FDialog.error(m_WindowNo, "Sales Invoice not allowed in AP Payment." + inv.getDocumentNo());
							return;
						}
						if (doc.getDocBaseType().equals("ARR") && inv.isSOTrx() == false) {
							FDialog.error(m_WindowNo,
									"Purchase Invoice not allowed in AR Receipt." + inv.getDocumentNo());
							return;
						}

						givenMovementList_msg = givenMovementList_msg + "" + "<tr>"
								+ "<td BGCOLOR='#87AFC7'><font size=-2>" + inv.getDocumentNo() + "</font></td>"
								+ "<td BGCOLOR='#FFFF00'><font size=-2>" + inv.getGrandTotal() + "</font></td>"
								+ "<td BGCOLOR='#FFFF00'><font size=-2>" + payamt + "</font></td>"
								+ "<td BGCOLOR='#FFFF00'><font size=-2>" + writeOffAmt + "</font></td>" + "</tr>";
					}
				}
				if (payTotal.compareTo(Env.ZERO) <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "Paid amount  not found for payment");
					return;
				}

				try {
					FDialog.ask(m_WindowNo, form, "Save Confirmation",
							givenMovementList_msg + "Do you want to Save Payment?", new Callback<Boolean>() {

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

			} else {
				try {
					FDialog.ask(m_WindowNo, form, "Save Confirmation", "Do you want to Save Payment?",
							new Callback<Boolean>() {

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
		} catch (Exception e1) {
			e1.printStackTrace();
		}

	}

	int paymentId = 0;
	int print_ID = 0;
	BigDecimal payTotal = Env.ZERO;

	private void payment_Save() {
		try {
			if (AD_Org_ID == 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Organization.");
				return;
			}
			if (trxDateField.getValue() == null) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Transaction Date .");
				return;
			}

			Timestamp DateAcct = (Timestamp) trxDateField.getValue();
			String isPeriodOpen1 = isPeriodOpen(DateAcct);
			if (isPeriodOpen1 != null && !isPeriodOpen1.equals("")) {
				isPeriodOpen1 = "Period for Transaction Date is not opened yet,Can not continue. <br>" + isPeriodOpen1;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen1);
				return;
			}
			if (invPayamt.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Payment amount must be greater than zero.");
				return;

			}

			// ============Added on 07-08-2017 by Shusmita============
			int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

			// boolean is_selected=false;
			MDocType doc = new MDocType(Env.getCtx(), C_DocType_ID, null);

			Savepoint sp1 = null;
			Boolean isCommit = true;
			info = "";
			trx = null;
			trx = Trx.get(Trx.createTrxName(trxName), true);
			/// trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
			/// trx.getConnection().setAutoCommit(false);
			sp1 = trx.setSavepoint("sp1");
			set_TrxName(trx.getTrxName());

			String paymentDocNo_str_All = "";
			String paymentID_str_All = "";
			boolean isHeaderSave = false;
			MAllocationHdr alloc = null;

			if (trx.isActive()) {
				try {
					String paymentDocNo_str = "";
					String TenderType = "";
					MPaymentExt pay = null;
					MRefList ref = new MRefList(Env.getCtx(), ad_ref_List_ID, null);
					String desc = descField.getValue();
					String ReferenceNo = billNoField.getValue();
					String Branch = branchField.getValue();
					Timestamp InstrumentDate = (Timestamp) instrDateField.getValue();
					boolean IsReceipt = true;

					if (isInvoice.isSelected()) {

						if (invList.size() == 1) {
							for (int i = 0; i < m_selectionList.size(); i++) {
								if (isSelectionSelected(m_selectionList.get(i))) {

									Vector line = (Vector) invList.get(i);
									int invID = (Integer) line.get(0);

									WNumberEditor payAmt = (WNumberEditor) line.get(1);
									WNumberEditor writeAmt = (WNumberEditor) line.get(2);
									BigDecimal payamt = (BigDecimal) payAmt.getValue();
									BigDecimal writeOffAmt = (BigDecimal) writeAmt.getValue();
									BigDecimal totalPayAmt = payamt.add(writeOffAmt);

									MInvoice inv = new MInvoice(Env.getCtx(), invID, null);
									BigDecimal unallocatedAmt = inv.getGrandTotal()
											.subtract(getUnAllocatedAmount(invID));
									BigDecimal overUnderPayAmt = unallocatedAmt.subtract(totalPayAmt);

									pay = new MPaymentExt(Env.getCtx(), 0, get_TrxName());
									pay.setAD_Org_ID(AD_Org_ID);
									pay.setIsReceipt(IsReceipt);
									pay.setC_BPartner_ID(inv.getC_BPartner_ID());
									pay.setDocStatus(pay.DOCSTATUS_Drafted);
									pay.setDocAction(pay.DOCACTION_Complete);
									pay.setDateAcct(DateAcct);
									pay.setDateTrx(DateAcct);
									if (C_Activity_ID > 0)
										pay.setC_Activity_ID(C_Activity_ID);
									pay.setC_BankAccount_ID(C_Bank_Account_ID);
									pay.setAD_OrgTrx_ID(AD_TrxOrg_ID);
									pay.setDescription(desc);
									pay.setC_Currency_ID(322); // BDT
									pay.setPayAmt(payamt);
									// pay.setR_PnRef_DC(accPay+"-"+payTo);
									// pay.setScrollNo(scrollno);
									pay.setC_Invoice_ID(invID);
									pay.setWriteOffAmt(writeOffAmt);
									pay.setOverUnderAmt(overUnderPayAmt);
									pay.setTenderType(ref.getValue());// TenderType);
									pay.setReferenceNo(ReferenceNo);
									pay.setC_Bank_ID(C_bank_ID);
									pay.setBranch(Branch);
									pay.setInstrumentDate(InstrumentDate);

									//
									boolean isSaveSO = pay.save();
									paymentId = pay.get_ID();

									if (!isSaveSO) {
										isCommit = false;
										info = info + "\n<font color=red size=3>Error : Payment not saved.<font>";
									} else {
										String sms = "";
										paymentId = pay.get_ID();
										paymentDocNo_str = pay.getDocumentNo();
										sms = paymentDocNo_str + " Payment Id:" + paymentId;
										if (paymentDocNo_str_All.equals("")) {
											paymentDocNo_str_All = paymentDocNo_str;
										} else {
											paymentDocNo_str_All = paymentDocNo_str_All + "," + paymentDocNo_str;
										}
										if (paymentID_str_All.equals("")) {
											paymentID_str_All = "" + paymentId;
										} else {
											paymentID_str_All = paymentID_str_All + "," + paymentId;
										}
									}
								}
							}
						} else {

							pay = new MPaymentExt(Env.getCtx(), 0, get_TrxName());
							pay.setAD_Org_ID(AD_Org_ID);
							pay.setIsReceipt(IsReceipt);
							pay.setC_BPartner_ID(m_C_BPartner_ID);
							pay.setDocStatus(pay.DOCSTATUS_Drafted);
							pay.setDocAction(pay.DOCACTION_Complete);
							pay.setDateAcct(DateAcct);
							pay.setDateTrx(DateAcct);
							if (C_Activity_ID > 0)
								pay.setC_Activity_ID(C_Activity_ID);
							pay.setC_BankAccount_ID(C_Bank_Account_ID);
							pay.setAD_OrgTrx_ID(AD_TrxOrg_ID);
							pay.setDescription(desc);
							pay.setC_Currency_ID(322); // BDT
							pay.setPayAmt(payTotal);
							pay.setTenderType(ref.getValue());// TenderType);
							pay.setReferenceNo(ReferenceNo);
							pay.setC_Bank_ID(C_bank_ID);
							pay.setBranch(Branch);
							pay.setInstrumentDate(InstrumentDate);
							//
							boolean isSaveSO = pay.save();
							paymentId = pay.get_ID();

							if (!isSaveSO) {
								isCommit = false;
								info = info + "\n<font color=red size=3>Error : Payment not saved.<font>";
							} else {
								String sms = "";
								paymentId = pay.get_ID();
								paymentDocNo_str = pay.getDocumentNo();
								sms = paymentDocNo_str + " Payment Id:" + paymentId;
								if (paymentDocNo_str_All.equals("")) {
									paymentDocNo_str_All = paymentDocNo_str;
								} else {
									paymentDocNo_str_All = paymentDocNo_str_All + "," + paymentDocNo_str;
								}
								if (paymentID_str_All.equals("")) {
									paymentID_str_All = "" + paymentId;
								} else {
									paymentID_str_All = paymentID_str_All + "," + paymentId;
								}

							}

							for (int i = 0; i < m_selectionList.size(); i++) {
								if (isSelectionSelected(m_selectionList.get(i))) {

									Vector line = (Vector) invList.get(i);
									int invID = (Integer) line.get(0);

									WNumberEditor payAmt = (WNumberEditor) line.get(1);
									WNumberEditor writeAmt = (WNumberEditor) line.get(2);
									BigDecimal payamt = (BigDecimal) payAmt.getValue();
									BigDecimal writeOffAmt = (BigDecimal) writeAmt.getValue();
									BigDecimal totalPayAmt = payamt.add(writeOffAmt);

									MInvoice inv = new MInvoice(Env.getCtx(), invID, null);
									BigDecimal unallocatedAmt = inv.getGrandTotal()
											.subtract(getUnAllocatedAmount(invID));
									BigDecimal overUnderPayAmt = unallocatedAmt.subtract(totalPayAmt);

									BigDecimal alloc_amt = payamt;

									if (payamt.compareTo(unallocatedAmt) > 0) {
										alloc_amt = unallocatedAmt;
									}

									if (!isHeaderSave && isCommit != false) {
										alloc = new MAllocationHdr(Env.getCtx(), 0, get_TrxName());
										alloc.setAD_Org_ID(inv.getAD_Org_ID());
										alloc.setC_Currency_ID(322); // BDT
										alloc.setDateAcct(DateAcct);
										alloc.setDateTrx(DateAcct);
										boolean isAllocSave = alloc.save();
										if (isAllocSave) {
											isHeaderSave = true;
										} else {
											info = info
													+ "\n<font color=red size=3>Error :Allocation header not saved.</font>";
											isCommit = false;
										}
									}

									if (isHeaderSave && alloc != null && alloc.getC_AllocationHdr_ID() > 0
											&& isCommit != false) {
										MAllocationLine aLine = new MAllocationLine(Env.getCtx(), 0, get_TrxName());
										aLine.setAD_Org_ID(inv.getAD_Org_ID());
										aLine.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());
										aLine.setC_BPartner_ID(m_C_BPartner_ID);
										aLine.setC_Invoice_ID(inv.getC_Invoice_ID());
										aLine.setDateTrx(DateAcct);
										aLine.setC_Payment_ID(pay.getC_Payment_ID());
										if (IsReceipt == true) {
											aLine.setAmount(alloc_amt);
											aLine.setWriteOffAmt(writeOffAmt);
											aLine.setOverUnderAmt(overUnderPayAmt);
										} else {
											aLine.setAmount(alloc_amt.negate());
											aLine.setWriteOffAmt(writeOffAmt.negate());
											aLine.setOverUnderAmt(overUnderPayAmt.negate());

										}
										if (!aLine.save()) {
											info = info
													+ "\n<font color=red size=3>Error :Allocation Line not saved for inv : "
													+ inv.getDocumentNo() + "</font>";
											isCommit = false;
										}
									}
								}
							}
						}
					} else {

						pay = new MPaymentExt(Env.getCtx(), 0, get_TrxName());
						pay.setAD_Org_ID(AD_Org_ID);
						pay.setIsReceipt(IsReceipt);
						pay.setC_BPartner_ID(m_C_BPartner_ID);
						pay.setDocStatus(pay.DOCSTATUS_Drafted);
						pay.setDocAction(pay.DOCACTION_Complete);
						pay.setDateAcct(DateAcct);
						pay.setDateTrx(DateAcct);
						if (C_Activity_ID > 0)
							pay.setC_Activity_ID(C_Activity_ID);
						pay.setC_BankAccount_ID(C_Bank_Account_ID);
						// pay.setAD_OrgTrx_ID(AD_TrxOrg_ID);
						pay.setDescription(desc);
						pay.setC_Currency_ID(322); // BDT
						pay.setPayAmt(invPayamt);
						pay.setTenderType(ref.getValue());// TenderType);
						pay.setReferenceNo(ReferenceNo);
						pay.setC_Bank_ID(C_bank_ID);
						pay.setBranch(Branch);
						pay.setInstrumentDate(InstrumentDate);

						pay.setC_Order_ID(order_ID);
						pay.setT_LetterOfCredit_ID(LCRef_ID);
						pay.setT_ProformaInvoice_ID(piref_ID);

						if (isAdvPay.isSelected()) {
							pay.setisAdvancePayment(true);
							pay.setadvCharge_ID(adv_C_Charge_ID);
						}
						if (T_ChequeBookPages_ID > 0) {
							// X_T_ChequeBookPages cbp = new X_T_ChequeBookPages(Env.getCtx(),
							// T_ChequeBookPages_ID, get_TrxName());
							// pay.setChequeNo(cbp.getName());
							// pay.setT_ChequeBookPages_ID(T_ChequeBookPages_ID);
						}

						boolean isSaveSO = pay.save();
						paymentId = pay.get_ID();

						if (!isSaveSO) {
							isCommit = false;
							info = info + "\n<font color=red size=3>Error : Payment not saved.<font>";
						} else {
							String sms = "";
							paymentId = pay.get_ID();
							paymentDocNo_str = pay.getDocumentNo();
							sms = paymentDocNo_str + " Payment Id:" + paymentId;
							if (paymentDocNo_str_All.equals("")) {
								paymentDocNo_str_All = paymentDocNo_str;
							} else {
								paymentDocNo_str_All = paymentDocNo_str_All + "," + paymentDocNo_str;
							}
							if (paymentID_str_All.equals("")) {
								paymentID_str_All = "" + paymentId;
							} else {
								paymentID_str_All = paymentID_str_All + "," + paymentId;
							}

						}
					}

					if (m_attachment != null) {

						//
						MAttachmentEntry[] entries = m_attachment.getEntries();
						MAttachment m_attachment1 = new MAttachment(Env.getCtx(), MPaymentExt.Table_ID, pay.get_ID(),
								get_TrxName());
						for (int i = 0; i < entries.length; i++) {
							MAttachmentEntry entry = entries[i];
							m_attachment1.addEntry(entry);
						}
						if (!m_attachment1.save()) {
							isCommit = false;
							info = "Error :Attachment Not Saved";
						} else {
						}
						m_attachment = null;
					}

					boolean isProcessed = false;
					if (isCommit != false) {

						/*
						 * if(T_ChequeBookPages_ID >0 ) { X_T_ChequeBookPages cbp = new
						 * X_T_ChequeBookPages(Env.getCtx(), T_ChequeBookPages_ID, get_TrxName());
						 * cbp.setIsPaid(true); if(!cbp.save()) { isCommit=false;
						 * info=info+"\n<font color=red size=3>Error : Cheque Book Pagea Not Updated.\n"
						 * ; } }
						 */

						/*
						 * isProcessed=pay.processIt(pay.DOCACTION_Prepare); if(isProcessed && isCommit
						 * !=false) { boolean isInvSave=pay.save(); if(!isInvSave) { isCommit=false;
						 * info=info+"\n<font color=red size=3>Error : Payment  Not Saved.\n"; } } else{
						 * isCommit=false;
						 * info=info+"\n<font color=red size=3>Error : Payment :"+pay.getDocumentNo()
						 * +" Not In Progress.\n"; }
						 */

					}

					if (isCommit != false) {
						/// trx.getConnection().commit();
						trx.commit();
						info = info + " Payment Document No : " + paymentDocNo_str_All;
						info = "<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"
								+ info + "</n>";
						// SessionManager.getAppDesktop().closeActiveWindow();
						FDialog.info(m_WindowNo, form,
								"Payment Document no : " + paymentDocNo_str_All + " is saved Successfully.");
						clearAll();

					} else {
						FDialog.info(m_WindowNo, form, "Payment not saved.Please try Again. <br>" + info);
						if (sp1 != null) {
							try {
								/// trx.getConnection().rollback(sp1);
								trx.rollback(sp1);
							} catch (Exception e1) {
								// System.out.println("Excep111"+e1.getMessage());
							}
						}
					}

				} catch (Exception ex) {
					isSave = false;
					if (sp1 != null) {
						try {
							/// trx.getConnection().rollback(sp1);
							trx.rollback(sp1);
						} catch (Exception e1) {
							// System.out.println("Excep111"+e1.getMessage());
						}
						FDialog.info(m_WindowNo, form, "Payment not saved.Please try Again.");
					}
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
			FDialog.info(m_WindowNo, form, "Payment not saved.Please try Again.");
		} finally {
			if (trx != null) {
				trx.close();
				trx = null;
			}
		}
	}

	private void clearAll() {
		// bankAccField.removeAllItems();
		bankAcctSearch.setValue(null);
		bankAcctSearch.actionRefresh();
		instrumentField.removeAllItems();
		instrDateField.setValue(null);
		trxDateField.setValue(null);
		branchField.setValue(null);
		bankField.removeAllItems();
		billNoField.setValue(null);
		invPayAmtField.setValue(null);// Env.ZERO);
		descField.setValue(null);
		invPayamt = Env.ZERO;
		m_C_BPartner_ID = 0;
		bpartnerSearch.setValue(null);
		bpartnerSearch.actionRefresh();
		C_Bank_Account_ID = 0;
		C_bank_ID = 0;
		tenderno = 0;
		bpartnerSearch.setValue(null);
		ad_ref_List_ID = 0;
		trxDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		instrDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));

		/*
		 * KeyNamePair[] bankAccFieldKeyNamePair = getBankAcc(); Object
		 * bankAccFieldvalue =null; getdefaultBankAcct_ID(); for (int i = 0; i <
		 * bankAccFieldKeyNamePair.length; i++) {
		 * bankAccField.appendItem(bankAccFieldKeyNamePair[i].getName(),
		 * bankAccFieldKeyNamePair[i]); bankAccFieldvalue=
		 * bankAccFieldKeyNamePair[i].getKey(); int Bank_Account_ID=Integer.valueOf(
		 * bankAccFieldvalue+"").intValue();
		 * 
		 * if(defaultBankAcct_ID ==Bank_Account_ID) { bankAccField.setSelectedIndex(i);
		 * C_Bank_Account_ID = Bank_Account_ID; } }
		 */

		KeyNamePair[] refNamePair = getRef();
		for (int i = 0; i < refNamePair.length; i++) {
			instrumentField.appendItem(refNamePair[i].getName(), refNamePair[i]);
		}
		KeyNamePair[] bankFieldKeyNamePair = getBank();
		for (int i = 0; i < bankFieldKeyNamePair.length; i++) {
			bankField.appendItem(bankFieldKeyNamePair[i].getName(), bankFieldKeyNamePair[i]);
		}
		bFile.setLabel(Msg.getMsg(Env.getCtx(), "FileImportFile"));
		m_attachment = null;
		region_ID = 0;
		regionListField.removeAllItems();
		KeyNamePair[] regionListFieldKeyNamePair = getregion();
		for (int i = 0; i < regionListFieldKeyNamePair.length; i++) {
			regionListField.appendItem(regionListFieldKeyNamePair[i].getName(), regionListFieldKeyNamePair[i]);
		}
		m_C_BPartner_ID = 0;
		/*
		 * bpartnerList.removeAllItems(); KeyNamePair[] bpFieldKeyNamePair = getbp();
		 * for (int i = 0; i < bpFieldKeyNamePair.length; i++) {
		 * bpartnerList.appendItem(bpFieldKeyNamePair[i].getName(),
		 * bpFieldKeyNamePair[i]); }
		 */
		bpartnerSearch.setValue(null);
		// invField.setValue(null);
		// invField.setValue("");
		C_Invoice_ID = 0;
		invField.removeAllItems();
		KeyNamePair[] invFieldKeyNamePair = getUnpaidInv();
		for (int i = 0; i < invFieldKeyNamePair.length; i++) {
			invField.appendItem(invFieldKeyNamePair[i].getName(), invFieldKeyNamePair[i]);
		}
		invField.setEnabled(false);
		invIDList.clear();
		invList.clear();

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
		isInvoice.setSelected(false);
		isAdvPay.setSelected(false);
		row1charge.setVisible(false);
		row1invoice.setVisible(false);
		grptotalPanel.setVisible(false);

		adv_C_Charge_ID = 0;
		chargeField.removeAllItems();
		KeyNamePair[] chargeFieldKeyNamePair = getAdvCharge();
		for (int i = 0; i < chargeFieldKeyNamePair.length; i++) {
			chargeField.appendItem(chargeFieldKeyNamePair[i].getName(), chargeFieldKeyNamePair[i]);
		}
		C_BP_Group_ID = 0;
		bpgField.removeAllItems();
		KeyNamePair[] bpgFieldKeyNamePair = getBPGroup();
		for (int i = 0; i < bpgFieldKeyNamePair.length; i++) {
			bpgField.appendItem(bpgFieldKeyNamePair[i].getName(), bpgFieldKeyNamePair[i]);
		}
		addressField.setValue("");
		chequeno = "";
		T_ChequeBook_ID = 0;
		T_ChequeBookPages_ID = 0;
		chequeBookField.removeAllItems();
		chequeBookPagesField.removeAllItems();

		TotalinvoiceamtField.setValue(df.format(Env.ZERO));
		TotalunallocField.setValue(df.format(Env.ZERO));
		TotalpayField.setValue(df.format(Env.ZERO));
		TotalunderamtField.setValue(df.format(Env.ZERO));

		row1Ref.setVisible(false);
		order_ID = 0;
		OrderRefField.removeAllItems();
		KeyNamePair[] OrderRefFieldKeyNamePair = getOrderRef();

		for (int i = 0; i < OrderRefFieldKeyNamePair.length; i++) {
			OrderRefField.appendItem(OrderRefFieldKeyNamePair[i].getName(), OrderRefFieldKeyNamePair[i]);
		}

		piref_ID = 0;
		KeyNamePair[] PIRefFieldKeyNamePair = getPIRef();
		PIRefField.removeAllItems();
		for (int i = 0; i < PIRefFieldKeyNamePair.length; i++) {
			PIRefField.appendItem(PIRefFieldKeyNamePair[i].getName(), PIRefFieldKeyNamePair[i]);
		}

		LCRef_ID = 0;
		KeyNamePair[] LCRefFieldKeyNamePair = getLCRef();
		LCRefField.removeAllItems();
		for (int i = 0; i < LCRefFieldKeyNamePair.length; i++) {
			LCRefField.appendItem(LCRefFieldKeyNamePair[i].getName(), LCRefFieldKeyNamePair[i]);
		}

		/*
		 * invField.setValue(null); invField.setValue(""); salesRepField.setValue("");
		 * C_Invoice_ID=0; invPayamt = Env.ZERO; invTotalField.setValue("");
		 * unpaid_invTotalField.setValue(""); m_selectionList.clear();
		 * //billNoField.setValue(""); if(productColRow !=null) {
		 * productColRow.getChildren().clear(); }
		 * 
		 * if(productRows !=null) { productRows.getChildren().clear(); }
		 * 
		 * if(productRow !=null) { productRow.getChildren().clear(); }
		 * 
		 * grptotalPanel.getChildren().clear(); m_selectionList.clear();
		 * invList.clear(); invIDList.clear(); hm.clear();
		 * actualPayAmtField.setValue(null); payAmtField.setValue(Env.ZERO);
		 * invField.setFocus(true);
		 * 
		 * //invPayAmtField.setValue(Env.ZERO);
		 * //invField.getComponent().getTextbox().setFocus(true);
		 * /*bankAccField.clearSelection(); DocField.clearSelection();
		 * C_Bank_Account_ID=0; C_DocType_ID=0;
		 */
	}

	private void cmd_selection(Object source) {
		/*
		 * if(source == aitField){
		 * 
		 * if(isSelectionSelected(vatField)){ FDialog.info(m_WindowNo, form,
		 * "VAT is already selected. Please deselect that and select AIT again.");
		 * aitField.setSelected(false); return; }
		 * 
		 * if(isSelectionSelected(aitField)){ chargeField.setEnabled(true);
		 * bpartnerField.setReadWrite(false); m_C_BPartner_ID=0; addInvoice();
		 * invField.setValue(null); invField.setReadWrite(false); payToField.
		 * setValue("Govt. Collection A/C No. 4410001001515, Sonali Bank Limited, Jhikatala Br. Dhaka."
		 * ); } else{ chargeField.setEnabled(false); bpartnerField.setReadWrite(true);
		 * m_C_BPartner_ID=0; addInvoice(); invField.setValue(null);
		 * invField.setReadWrite(true); payToField.setValue("");
		 * 
		 * }
		 * 
		 * }
		 */
		/*
		 * else if(source == vatField){
		 * 
		 * if(isSelectionSelected(aitField)){ FDialog.info(m_WindowNo, form,
		 * "AIT is already selected. Please deselect that and select VAT again.");
		 * vatField.setSelected(false); return; } if(isSelectionSelected(vatField)){
		 * chargeField.setEnabled(false); bpartnerField.setReadWrite(false);
		 * m_C_BPartner_ID=0; addInvoice(); invField.setValue(null);
		 * invField.setReadWrite(true); payToField.
		 * setValue("Govt. Collection A/C No. 4410001001515, Sonali Bank Limited, Jhikatala Br. Dhaka."
		 * );
		 * 
		 * } else{ chargeField.setEnabled(false); bpartnerField.setReadWrite(true);
		 * m_C_BPartner_ID=0; addInvoice(); invField.setValue(null);
		 * invField.setReadWrite(true); payToField.setValue(""); }
		 * 
		 * }
		 */
		if (source == allSelectField) {

		} else {

		}
		// log.log(Level.SEVERE, "not found - " + source);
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
			if (value != "") {
				AD_Org_ID = Integer.parseInt(("" + value));

			} else {
				AD_Org_ID = 0;

			}

			C_Bank_Account_ID = 0;
			bankAcctSearch.setValue(null);
			Env.setContext(Env.getCtx(), form.getWindowNo(), "AD_Org_ID", AD_Org_ID);
			bankAcctSearch.actionRefresh();

			C_Invoice_ID = 0;
			invField.removeAllItems();
			KeyNamePair[] invFieldKeyNamePair = getUnpaidInv();
			for (int i = 0; i < invFieldKeyNamePair.length; i++) {
				invField.appendItem(invFieldKeyNamePair[i].getName(), invFieldKeyNamePair[i]);
			}

		} else if (name.equals("C_BankAccount_ID")) {
			C_Bank_Account_ID = 0;

			if (value != null) {
				C_Bank_Account_ID = ((Integer) value).intValue();
			} else {
				C_Bank_Account_ID = 0;
			}
			// ===============branch
			BranchNameLabel.setValue("");
			if (C_Bank_Account_ID > 0) {
				MBankAccount ba = MBankAccount.get(Env.getCtx(), C_Bank_Account_ID);
				if (ba.getBBAN() != null) {
					BranchNameLabel.setValue("" + ba.getBBAN());
				}
			}
			chequeno = "";
			T_ChequeBook_ID = 0;
			chequeBookField.removeAllItems();
			;
			KeyNamePair[] CBPair = getChequeBook(C_Bank_Account_ID);

			for (int i = 0; i < CBPair.length; i++) {
				chequeBookField.appendItem(CBPair[i].getName(), CBPair[i]);
			}
			T_ChequeBookPages_ID = 0;
			chequeBookPagesField.removeAllItems();
		} else if (name.equals("C_BPartner_ID")) {
			if (value != null) {
				bpartnerSearch.setValue(value);
				m_C_BPartner_ID = ((Integer) value).intValue();

			} else {
				bpartnerSearch.setValue(value);
				m_C_BPartner_ID = 0;
			}

			C_Invoice_ID = 0;
			invField.removeAllItems();
			KeyNamePair[] invFieldKeyNamePair = getUnpaidInv();
			for (int i = 0; i < invFieldKeyNamePair.length; i++) {
				invField.appendItem(invFieldKeyNamePair[i].getName(), invFieldKeyNamePair[i]);
			}
			// =========get address
			addressField.setValue("");
			String address = "";
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			String sql = "";
			try {
				sql = ("select cbl.C_BPartner_Location_ID,address1 from C_Location "
						+ " join C_BPartner_Location cbl on cbl.C_Location_ID=C_Location.C_Location_Id "
						+ " join C_BPartner cb on cb.C_BPartner_ID=cbl.C_BPartner_ID " + " where cb.C_BPartner_ID="
						+ m_C_BPartner_ID +
						// " and isshipto='Y'"+
						" ");
				// System.out.println("sql"+sql);
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()) {
					address = rs.getString(2);

				}
				rs.close();
				pstmt.close();
			} catch (SQLException e2) {
				log.log(Level.SEVERE, sql.toString(), e2);
			}
			if (address != null) {

				addressField.setValue(address);
			}

			order_ID = 0;
			OrderRefField.removeAllItems();
			KeyNamePair[] OrderRefFieldKeyNamePair = getOrderRef();

			for (int i = 0; i < OrderRefFieldKeyNamePair.length; i++) {
				OrderRefField.appendItem(OrderRefFieldKeyNamePair[i].getName(), OrderRefFieldKeyNamePair[i]);
			}

		} else if (name.equals("C_Invoice_ID")) {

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
			hm.clear();
			BigDecimal totalPayment = Env.ZERO;

			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					Vector invLine = (Vector) invList.get(i);
					int invID = (Integer) invLine.get(0);
					WNumberEditor payAmt = (WNumberEditor) invLine.get(1);
					WNumberEditor writeAmt = (WNumberEditor) invLine.get(2);
					WNumberEditor overUnderPayment = (WNumberEditor) invLine.get(3);

					MInvoice inv = new MInvoice(Env.getCtx(), invID, null);
					BigDecimal unallocatedAmt = inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));

					BigDecimal payamt = Env.ZERO;

					if (payAmt.getValue() != null)
						payamt = (BigDecimal) payAmt.getValue();

					BigDecimal writeOffAmt = Env.ZERO;

					if (writeAmt.getValue() != null) {
						writeOffAmt = (BigDecimal) writeAmt.getValue();
					}

					BigDecimal overUnderPayAmt = (unallocatedAmt).subtract(payamt.add(writeOffAmt));
					overUnderPayment.setValue(overUnderPayAmt);

					if (overUnderPayAmt.compareTo(Env.ZERO) > 0 && overUnderPayAmt.compareTo(Env.ONE) < 0) {
						writeAmt.setValue(overUnderPayAmt);
					}

					totalPayment = totalPayment.add(payamt);

					int key = inv.getC_BPartner_ID();

					if (hm.containsKey(key)) {
						ArrayList invlist = (ArrayList) hm.get(key);
						BigDecimal payTotal = ((BigDecimal) invlist.get(invlist.size() - 1)).add(payamt);
						invlist.remove(invlist.size() - 1);
						invlist.add(invLine);
						invlist.add(payTotal);

						hm.put(key, invlist);
					} else {
						ArrayList invlist = new ArrayList();
						invlist.add(invLine);
						invlist.add(payamt);
						hm.put(key, invlist);
					}
				}
				addtotal();
			}

			payAmtField.setValue(totalPayment);
		} else if (name.equals("writeOffAmt")) {
			hm.clear();
			BigDecimal totalPayment = Env.ZERO;

			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					Vector invLine = (Vector) invList.get(i);
					int invID = (Integer) invLine.get(0);
					WNumberEditor payAmt = (WNumberEditor) invLine.get(1);
					WNumberEditor writeAmt = (WNumberEditor) invLine.get(2);
					WNumberEditor overUnderPayment = (WNumberEditor) invLine.get(3);

					BigDecimal payamt = Env.ZERO;
					BigDecimal writeOffAmt = Env.ZERO;
					MInvoice inv = new MInvoice(Env.getCtx(), invID, null);

					BigDecimal unallocatedAmt = inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));

					if (payAmt.getValue() != null)
						payamt = (BigDecimal) payAmt.getValue();

					if (writeAmt.getValue() != null) {
						writeOffAmt = (BigDecimal) writeAmt.getValue();
					}

					/*
					 * if(writeOffAmt.compareTo(Env.ZERO)<0) { FDialog.error(m_WindowNo, this,
					 * "Error",
					 * "Write Off amount can not be less than zero for invoice : "+inv.getDocumentNo
					 * ()); return; }
					 */
					if ((writeOffAmt.abs()).compareTo(Env.ONE) > 0) {
						// FDialog.error(m_WindowNo, form, "Error", "Write Off amount should be less
						// than one for invoice : "+inv.getDocumentNo());
						// return;
					}

					BigDecimal overUnderPayAmt = (unallocatedAmt).subtract(payamt.add(writeOffAmt));
					overUnderPayment.setValue(overUnderPayAmt);

					if (writeAmt.getValue() != null) {
						// payamt=payamt.subtract(writeOffAmt);
						payAmt.setValue(payamt);
					}

					totalPayment = totalPayment.add(payamt);

					int key = inv.getC_BPartner_ID();

					if (hm.containsKey(key)) {
						ArrayList invlist = (ArrayList) hm.get(key);
						BigDecimal payTotal = ((BigDecimal) invlist.get(invlist.size() - 1)).add(payamt);
						invlist.remove(invlist.size() - 1);
						invlist.add(invLine);
						invlist.add(payTotal);

						hm.put(key, invlist);
					} else {
						ArrayList invlist = new ArrayList();
						invlist.add(invLine);
						invlist.add(payamt);
						hm.put(key, invlist);
					}
				}
			}

			payAmtField.setValue(totalPayment);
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
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_ARReceipt)) {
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

	private String terrCustomerQuery() {

		Timestamp now = new Timestamp(System.currentTimeMillis());
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		String text = dateFormat.format(now);
		MUser user = new MUser(Env.getCtx(), loginUser_ID, null);
		int c_bpartner_ID = user.getC_BPartner_ID();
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
				+ text + "' " + "	)) " + " " + "where   rg.levelno=5 and rg.AD_Org_ID=" + AD_Org_ID + " " + " "
				+ "order by terrName " + " " + ") tr " + " " + "left join " + " "
				+ "(Select distinct cs.C_BPartner_ID as areaBP_ID, rg.name as area,rg.value as areaCode,bp.value||'-'||bp.name as areaOff,srgm.C_SalesRegion_Parent_ID,rg.C_SalesRegion_ID,bp.value as areaEmpID "
				+ " " + "from    C_SalesRegion rg "
				+ "	left join T_SupervisorAssignment cs on (rg.C_SalesRegion_ID=cs.C_SalesRegion_ID and cs.datestart = (Select max(datestart) from T_SupervisorAssignment where C_SalesRegion_ID=rg.C_SalesRegion_ID and datestart <= '"
				+ text + "' " + "	) and (cs.datefinish is null or cs.datefinish >= '" + text + "')) "
				+ "	left join C_BPartner bp on (bp.C_BPartner_ID=cs.C_BPartner_ID) "
				+ "	left join T_SalesRegionMapping srgm on (srgm.C_SalesRegion_ID=rg.C_SalesRegion_ID and srgm.datestart=(Select max(datestart) from T_SalesRegionMapping where C_SalesRegion_ID=rg.C_SalesRegion_ID and datestart <= '"
				+ text + "' " + "	)) "
				+ "	left join C_SalesRegion prg on (prg.C_SalesRegion_ID=srgm.C_SalesRegion_Parent_ID) "
				+ "	left join T_SalesRegionMapping srgm1 on (srgm1.C_SalesRegion_ID=prg.C_SalesRegion_ID and srgm1.datestart=(Select max(datestart) from T_SalesRegionMapping where C_SalesRegion_ID=prg.C_SalesRegion_ID and datestart <= '"
				+ text + "' " + "	)) " + " " + "where   rg.levelno=4 and rg.AD_Org_ID=" + AD_Org_ID + " " + " "
				+ "order by area " + " " + ")ar on (tr.C_SalesRegion_Parent_ID=ar.C_SalesRegion_ID) " + " "
				+ "left join " + " "
				+ "(Select distinct cs.C_BPartner_ID as regionBP_ID,rg.name as region,rg.value as regionCode,bp.value||'-'||bp.name as regionOff,srgm.C_SalesRegion_Parent_ID "
				+ "	,rg.C_SalesRegion_ID,bp.value as regionEmpID " + " " + "from    C_SalesRegion rg "
				+ "	left join T_SupervisorAssignment cs on (rg.C_SalesRegion_ID=cs.C_SalesRegion_ID and cs.datestart = (Select max(datestart) from T_SupervisorAssignment where C_SalesRegion_ID=rg.C_SalesRegion_ID and datestart <= '"
				+ text + "' " + "	) and (cs.datefinish is null or cs.datefinish >= '" + text + "')) "
				+ "	left join C_BPartner bp on (bp.C_BPartner_ID=cs.C_BPartner_ID) "
				+ "	left join T_SalesRegionMapping srgm on (srgm.C_SalesRegion_ID=rg.C_SalesRegion_ID and srgm.datestart=(Select max(datestart) from T_SalesRegionMapping where C_SalesRegion_ID=rg.C_SalesRegion_ID and datestart <= '"
				+ text + "' " + "	)) "
				+ "	left join C_SalesRegion prg on (prg.C_SalesRegion_ID=srgm.C_SalesRegion_Parent_ID) "
				+ "	left join T_SalesRegionMapping srgm1 on (srgm1.C_SalesRegion_ID=prg.C_SalesRegion_ID and srgm1.datestart=(Select max(datestart) from T_SalesRegionMapping where C_SalesRegion_ID=prg.C_SalesRegion_ID and datestart <= '"
				+ text + "' " + "	)) " + " " + "where rg.levelno=3 and rg.AD_Org_ID=" + AD_Org_ID + " " + " " + " "
				+ "order by region " + " " + ")rgr on (ar.C_SalesRegion_Parent_ID=rgr.C_SalesRegion_ID) " + " "
				+ "left join  " + "( "
				+ "Select  territory_ID,bp.value as cus_val,bp.name as customer,cs.datefinish as enddate,bp.C_BPartner_ID as customer_id "
				+ " " + "from    T_CustomerAssignment cs  "
				+ "	join C_BPartner bp on (bp.C_BPartner_ID=cs.C_BPartner_ID) " + " " + "where    datestart <=  '"
				+ text + "' "
				+ "	 and cs.datestart = (Select max(datestart) from T_CustomerAssignment where C_Bpartner_ID=bp.c_bpartner_id and datestart <= '"
				+ text + "')	 " + "	and (cs.datefinish is null or cs.datefinish >= '" + text + "') " + " "
				+ "order by territory_ID " + ") customer on (customer.territory_ID = tr.C_SalesRegion_ID) " + " "
				+ "where (terrBP_ID=" + c_bpartner_ID + " or areaBP_ID=" + c_bpartner_ID + " or regionBP_ID="
				+ c_bpartner_ID + ") " + " "
				+ "order by region,regionOff,area,areaOff,terrName,terrOfficer,customer  )";

		return sql;

	}

	private KeyNamePair[] getregion() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());

		String sql = "" + " Select C_SalesRegion_ID,name from " + " C_SalesRegion  "
				+ " WHERE isActive='Y' and AD_Client_ID=" + AD_Client_ID + " " + " and levelno = 4 " // AND AD_Org_ID =
																										// " +AD_Org_ID
				+ " order by name";
		return DB.getKeyNamePairs(sql, true);

	}

	private KeyNamePair[] getbp() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String extq = "";
		if (C_BP_Group_ID > 0) {
			extq = " and C_BP_Group_ID =" + C_BP_Group_ID + " ";
		}
		String sql = "" + " Select C_Bpartner_ID,name " + "from  C_Bpartner  " + " WHERE isActive='Y' and AD_Client_ID="
				+ AD_Client_ID + " "
				// + " and isVendor ='Y' "
				+ extq + " order by name";
		return DB.getKeyNamePairs(sql, true);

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
				+ text + "' " + "	)) " + " " + "where   rg.levelno=5 " + // and (cs.AD_Org_ID="+AD_Org_ID+" or
																			// "+AD_Org_ID+" is null )" +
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
				+ text + "' " + "	)) " + " " + "where   rg.levelno=4 " + // and (cs.AD_Org_ID="+AD_Org_ID+" or
																			// "+AD_Org_ID+" is null)" +
				" " + "order by area " + " " + ")ar on (tr.C_SalesRegion_Parent_ID=ar.C_SalesRegion_ID) " + " "
				+ "left join  " + "( "
				+ "Select  territory_ID,bp.value as cus_val,bp.name as customer,cs.datefinish as enddate,bp.C_BPartner_ID as customer_id "
				+ " " + "from    T_CustomerAssignment cs  "
				+ "	join C_BPartner bp on (bp.C_BPartner_ID=cs.C_BPartner_ID) " + " " + "where    datestart <=  '"
				+ text + "' "
				+ "	 and cs.datestart = (Select max(datestart) from T_CustomerAssignment where C_Bpartner_ID=bp.c_bpartner_id and datestart <= '"
				+ text + "')	 " + "	and (cs.datefinish is null or cs.datefinish >= '" + text + "') " + " "
				+ "order by territory_ID " + ") customer on (customer.territory_ID = tr.C_SalesRegion_ID) " + " "
				+ " where ar.C_SalesRegion_ID =" + region_ID + " " + "  )";

		return sql;

	}

	// ===Added by ayesha
	private KeyNamePair[] getAdvCharge() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select c.C_Charge_ID,c.name " + " from C_Charge c "
				+ " JOIN C_ChargeType ct ON (ct.C_ChargeType_ID = c.C_ChargeType_ID) "
				+ " where lower(ct.name) like '%advance%' " + " and c.ad_client_id=" + AD_Client_ID
				+ " order by c.name ";

		return DB.getKeyNamePairs(sql, true);
	}
}
