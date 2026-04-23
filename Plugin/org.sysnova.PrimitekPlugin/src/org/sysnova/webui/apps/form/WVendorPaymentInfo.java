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
import org.adempiere.webui.apps.AEnv;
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
import org.adempiere.webui.component.Window;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
//import org.adempiere.webui.event.ValueChangeEvent;
//import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MAttachment;
import org.compiere.model.MBPartner;
import org.compiere.model.MBankAccount;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MPayment;
import org.compiere.model.MPeriod;
import org.compiere.model.MRefList;
import org.compiere.model.MUser;
//import org.compiere.model.X_T_ChequeBookPages;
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
public class WVendorPaymentInfo extends Window implements EventListener, ValueChangeListener {

	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WVendorPaymentInfo.class);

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
	private Listbox bankAccField = new Listbox();

	private Label DocLabel = new Label("Document Type");
	private Listbox DocField = new Listbox();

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
	private Textbox invField = new Textbox();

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

	private Label bankLabel = new Label("Bank");
	private Listbox bankField = new Listbox();

	int tenderno = 0;
	int C_bank_ID = 0;

	// private MAttachment m_attachment = null;

	private Label paymentLabel = new Label("Payment");
	private Label paymentfieldLabel = new Label("");
	// private Listbox paymentField = new Listbox();

	int C_payment_ID = 0;
	int ad_ref_List_ID = 0;
	int m_WindowNo = 0;
	Vector prevlineMap = new Vector();
	int m_C_payment_ID = 0;

	private Label addressLabel = new Label("Address");
	private Label addressField = new Label();

	private Label chequeBookLabel = new Label("Cheque Book");
	private Listbox chequeBookField = new Listbox();
	int T_ChequeBook_ID = 0;
	private Label chequeBookPagesLabel = new Label("Cheque No");
	private Listbox chequeBookPagesField = new Listbox();
	int T_ChequeBookPages_ID = 0;
	String chequeno = "";
	DecimalFormat df = new DecimalFormat("#,###.##");
	private ArrayList invLabelList = new ArrayList();

	/////////////////////////////////////////////////////////////

	public WVendorPaymentInfo() {

	}

	public WVendorPaymentInfo(int window_no, int C_payment_ID, Vector lMap) {
		m_WindowNo = window_no;
		// M_MovementLine_ID=moveLine_ID;

		prevlineMap = lMap;
		m_C_payment_ID = C_payment_ID;
		initForm();
		this.setHeight("90%");
		this.setWidth("95%");

		AEnv.showWindow(this);
	}

	/**
	 * Initialize Panel
	 * 
	 * @param WindowNo window
	 * @param frame    parent frame
	 */

	protected void initForm() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			loginUser_ID = Env.getAD_User_ID(Env.getCtx());
			AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
			AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());

			dynParameter();

			if (AD_Org_ID <= 0) {
				FDialog.error(m_WindowNo, this, "Error", " Don't Login with * Organization .");
				return;
			}

			int StatusID = getStatusID();

			createMainPanel();
			createSelectionPanel();
			allocationPanel(m_C_payment_ID);

			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init

	ArrayList allocationLineList = new ArrayList();

	private void allocationPanel(int C_payment_ID) {
		allocationLineList.clear();

		getAllocatedLine(C_payment_ID);

		if (allocationLineList.size() > 0) {
			addInvoice();
			for (int i = 0; i < allocationLineList.size(); i++) {
				Vector allocLine = (Vector) allocationLineList.get(i);
				addInvoiceLine(allocLine, i);
			}
			invPayAmtField.setReadWrite(false);
			bpartnerSearch.setReadWrite(false);
		} else {
			invPayAmtField.setReadWrite(true);
		}
	}

	private void getAllocatedLine(int C_payment_ID) {
		allocationLineList.clear();

		String sql = " Select  al.C_AllocationHdr_ID,al.C_AllocationLine_ID,al.C_Invoice_ID "
				+ ",abs(al.amount) ,abs(al.writeoffamt), abs(al.overunderamt)" + " from C_AllocationLine al "
				+ " join C_AllocationHdr ah on (ah.C_AllocationHdr_ID=al.C_AllocationHdr_ID)" + " where  " // al.C_Invoice_ID="
																											// +
																											// C_Invoice_ID
																											// and
				+ " 	 al.C_payment_ID = " + C_payment_ID + " and ah.docstatus in ('DR','CO') ";

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while (rs.next()) {

				Vector line = new Vector();
				line.add(rs.getInt(1));
				line.add(rs.getInt(2));
				line.add(rs.getInt(3));
				WNumberEditor actualPayAmtField = new WNumberEditor("actualPayAmtField", false, false, true,
						DisplayType.Amount, "");
				actualPayAmtField.setValue(rs.getBigDecimal(4));
				actualPayAmtField.addValueChangeListener(this);
				line.add(actualPayAmtField);

				WNumberEditor writeoffamtField = new WNumberEditor("writeoffamtField", false, false, true,
						DisplayType.Amount, "");
				writeoffamtField.setValue(rs.getBigDecimal(5));
				line.add(writeoffamtField);

				WNumberEditor overunderamtField = new WNumberEditor("overunderamtField", false, false, true,
						DisplayType.Amount, "");
				overunderamtField.setValue(rs.getBigDecimal(6));
				line.add(overunderamtField);

				allocationLineList.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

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
		bpartnerField.setReadWrite(false);

		// BPartner
		/*
		 * int AD_Column_ID_inv = 3484; // C_BPartner.C_BPartner_ID MLookup lookupInv =
		 * MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID_inv,
		 * DisplayType.Search); invField = new WSearchEditor("C_Invoice_ID", true,
		 * false, true, lookupInv); invField.addValueChangeListener(this);
		 */

		MUser user = new MUser(Env.getCtx(), loginUser_ID, null);
		String validationcode = " C_BPartner.isActive='Y' ";
		/*
		 * + "  (select  cust.c_bpartner_ID from t_supervisorassignment super " +
		 * " join t_customerassignment cust on( super.c_salesregion_ID = cust.territory_ID) "
		 * + " join c_bpartner bp on (cust.c_bpartner_ID= bp.c_bpartner_ID)  " +
		 * " where super.c_bpartner_id = "+user.getC_BPartner_ID()+
		 * " and bp.AD_Client_ID = "+AD_Client_ID+")";
		 */
		MLookup partnerL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 2893 /* C_bpartner.C_bpartner_ID */,
				DisplayType.Table, Env.getLanguage(Env.getCtx()), "C_BPartner_ID", 192 /* C_BPartner Customers */,
				false, validationcode);
		bpartnerSearch = new WTableDirEditor("C_BPartner_ID", true, false, true, partnerL);
		bpartnerSearch.addValueChangeListener(this);
		//bpartnerSearch.setReadWrite(false);

		df.setMaximumFractionDigits(2);
		df.setMinimumFractionDigits(2);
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
		// row1.appendCellChild(orgLabel,1);
		// row1.appendCellChild(orgField.getComponent(),3);
		ZKUpdateUtil.setHflex(orgField.getComponent(), "true");

		row1.appendCellChild(paymentLabel, 1);
		MPaymentExt pay = new MPaymentExt(Env.getCtx(), m_C_payment_ID, null);
		paymentfieldLabel.setValue(pay.getDocumentNo());
		row1.appendCellChild(paymentfieldLabel, 3);
		paymentLabel.setStyle("font-weight:bold;");

		String status = pay.getDocStatus();

		/*
		 * paymentField.setRows(1); paymentField.setMold("select"); KeyNamePair[]
		 * pKeyNamePair = getPayment();
		 * 
		 * for (int i = 0; i < pKeyNamePair.length; i++) {
		 * paymentField.appendItem(pKeyNamePair[i].getName(), pKeyNamePair[i]); }
		 * row1.appendCellChild(paymentField,3); paymentField.addActionListener(this);
		 * paymentField.setStyle("width:250px");
		 */

		row1.appendCellChild(salesRepLabel, 1);
		// salesRepLabel.setStyle("font-weight:bold;font-size:11px");
		row1.appendCellChild(salesRepField2, 3);

		Sales_Rep_ID = loginUser_ID; // Env.getAD_User_ID(Env.getCtx());
		if (loginUser_ID == 0) {
			salesRepField2.setValue("System");
		}
		if (loginUser_ID > 0) {
			MUser usr = new MUser(Env.getCtx(), Sales_Rep_ID, null);
			salesRepField2.setValue(usr.getValue() + "-" + usr.getName());
		}
		salesRepLabel.setStyle("font-weight:bold;");
		
		row1.appendCellChild(trxDateLabel, 1);
		row1.appendCellChild(trxDateField.getComponent(), 3);
		trxDateLabel.setStyle("font-weight:bold;");
		
		row1 = rows.newRow();

		instrumentField.setRows(1);
		instrumentField.setMold("select");
		instrumentField.setName("Instrument type");
		/*
		 * KeyNamePair[] shiftPair = null ; ArrayList<KeyNamePair> list = new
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
		row1.appendCellChild(instrumentLabel, 1);
		instrumentLabel.setStyle("font-weight:bold;");
		
		KeyNamePair[] refNamePair = getRef();

		for (int i = 0; i < refNamePair.length; i++) {
			instrumentField.appendItem(refNamePair[i].getName(), refNamePair[i]);

			Object Fieldvalue = refNamePair[i].getKey();
			int new_ad_ref_List_ID = Integer.valueOf(Fieldvalue + "").intValue();
			MRefList ref = new MRefList(Env.getCtx(), new_ad_ref_List_ID, null);

			if (new_ad_ref_List_ID > 0 && ref.getValue().equals(pay.getTenderType())) {
				instrumentField.setSelectedIndex(i);
				ad_ref_List_ID = Integer.valueOf(Fieldvalue + "").intValue();
			}
		}

		row1.appendCellChild(instrumentField, 3);
		instrumentField.setWidth("200px");
		instrumentField.addActionListener(this);
		instrumentField.addEventListener(Events.ON_SELECT, this);

		Object bankAccFieldvalue = null;
		row1.appendCellChild(bankAccLabel, 1);
		bankAccField.setRows(1);
		bankAccField.setMold("select");
		KeyNamePair[] bankAccFieldKeyNamePair = getBankAcc();

		for (int i = 0; i < bankAccFieldKeyNamePair.length; i++) {
			bankAccField.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);

			bankAccFieldvalue = bankAccFieldKeyNamePair[i].getKey();
			int new_C_Bank_Account_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();

			if (new_C_Bank_Account_ID == pay.getC_BankAccount_ID()) {
				bankAccField.setSelectedIndex(i);
				C_Bank_Account_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();

			}
		}
		row1.appendCellChild(bankAccField, 3);
		bankAccField.addActionListener(this);
		bankAccField.setStyle("width:250px");
		bankAccLabel.setStyle("font-weight:bold;");

		row1.appendCellChild(instrDateLabel, 1);
		row1.appendCellChild(instrDateField.getComponent(), 3);
		instrDateLabel.setStyle("font-weight:bold;");

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");
		/*
		 * // X_T_ChequeBookPages cbp = new X_T_ChequeBookPages(Env.getCtx(),
		 * pay.getT_ChequeBookPages_ID(), get_TrxName());
		 * 
		 * chequeBookField.setRows(1); chequeBookField.setMold("select"); KeyNamePair[]
		 * CBPair = getChequeBook(C_Bank_Account_ID);
		 * 
		 * for (int i = 0; i < CBPair.length; i++) {
		 * chequeBookField.appendItem(CBPair[i].getName(), CBPair[i]);
		 * 
		 * int new_chequeBook_ID=Integer.valueOf( CBPair[i].getKey()+"").intValue();
		 * 
		 * if(new_chequeBook_ID ==cbp.getT_ChequeBook_ID() ) {
		 * 
		 * chequeBookField.setSelectedIndex(i); T_ChequeBook_ID
		 * =cbp.getT_ChequeBook_ID(); } }
		 * 
		 * row1.appendCellChild(chequeBookLabel,1);
		 * row1.appendCellChild(chequeBookField,3); chequeBookField.setWidth("250px");
		 * chequeBookField.addActionListener(this);
		 * chequeBookField.addEventListener(Events.ON_SELECT, this);
		 * 
		 * chequeBookPagesField.setRows(1); chequeBookPagesField.setMold("select");
		 * KeyNamePair[] CBPPair = getChequeBookPages(T_ChequeBook_ID,
		 * pay.getT_ChequeBookPages_ID());
		 * 
		 * for (int i = 0; i < CBPPair.length; i++) {
		 * chequeBookPagesField.appendItem(CBPPair[i].getName(), CBPPair[i]);
		 * 
		 * int new_chequeBook_ID=Integer.valueOf( CBPPair[i].getKey()+"").intValue();
		 * 
		 * if(new_chequeBook_ID == pay.getT_ChequeBookPages_ID() ) {
		 * 
		 * chequeBookPagesField.setSelectedIndex(i); T_ChequeBookPages_ID =
		 * pay.getT_ChequeBookPages_ID(); } }
		 * 
		 * row1.appendCellChild(chequeBookPagesLabel,1);
		 * row1.appendCellChild(chequeBookPagesField,7);
		 * chequeBookPagesField.setWidth("250px");
		 * chequeBookPagesField.addActionListener(this);
		 * chequeBookPagesField.addEventListener(Events.ON_SELECT, this);
		 * 
		 * MRefList ref = new MRefList(Env.getCtx(), ad_ref_List_ID, null);
		 * if(ref.getName().toLowerCase().equals("cheque")) {
		 * chequeBookField.setEnabled(true); chequeBookPagesField.setEnabled(true);
		 * }else { chequeBookField.setEnabled(false);
		 * chequeBookPagesField.setEnabled(false); }
		 */

		// row1 = rows.newRow();

		row1.appendCellChild(bpartnerLabel, 1);
		m_C_BPartner_ID = pay.getC_BPartner_ID();
		bpartnerSearch.setValue(m_C_BPartner_ID);
		row1.appendCellChild(bpartnerSearch.getComponent(), 3);
		ZKUpdateUtil.setHflex(bpartnerSearch.getComponent(), "true");
		bpartnerLabel.setStyle("font-weight:bold;");

		row1.appendCellChild(addressLabel, 1);
		row1.appendCellChild(addressField, 3);
		addressLabel.setStyle("font-weight:bold;");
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

		row1.appendCellChild(bankLabel, 1);
		bankLabel.setStyle("font-weight:bold;");
		bankField.setRows(1);
		bankField.setMold("select");
		KeyNamePair[] bankFieldKeyNamePair = getBank();

		for (int i = 0; i < bankFieldKeyNamePair.length; i++) {
			bankField.appendItem(bankFieldKeyNamePair[i].getName(), bankFieldKeyNamePair[i]);
			bankAccFieldvalue = bankFieldKeyNamePair[i].getKey();
			int new_C_bank_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();

			if (new_C_bank_ID == pay.getC_Bank_ID()) {
				bankField.setSelectedIndex(i);
				C_bank_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}
		}
		row1.appendCellChild(bankField, 3);
		bankField.addActionListener(this);
		bankField.setStyle("width:250px");

		row1 = rows.newRow();
		// row1.setStyle("border-width:0.1px;background:#F0F8FF");
		row1.appendCellChild(branchLabel, 1);
		branchLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(branchField, 3);
		branchField.setStyle("width:200px");
		/*
		 * branchField.setRows(1); branchField.setMold("select"); KeyNamePair[]
		 * bKeyNamePair = getBankBranch();
		 * 
		 * for (int i = 0; i < bKeyNamePair.length; i++) {
		 * branchField.appendItem(bKeyNamePair[i].getName(), bKeyNamePair[i]); }
		 * row1.appendCellChild(branchField,2); branchField.addActionListener(this);
		 */

		// row1 = rows.newRow();

		row1.appendCellChild(billNoLabel, 1);
		billNoLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(billNoField, 3);
		billNoField.addEventListener(Events.ON_OK, this);
		billNoField.addEventListener(Events.ON_CHANGE, this);

		row1.appendCellChild(invPayAmtLabel, 1);
		invPayAmtLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(invPayAmtField.getComponent(), 3);
		// invPayAmtField.setValue(Env.ZERO);
		invPayAmtField.addValueChangeListener(this);

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

		descLabel.setValue("Remarks");
		descField = new Textbox();
		descField.setValue("");
		descField.setMultiline(true);
		row1.appendCellChild(descLabel, 1);
		descField.setStyle("width:750px;");
		row1.appendCellChild(descField, 11);
		descLabel.setStyle("font-weight:bold;");
		// row1.setStyle("border-width:0.1px;background:#F0F8FF");

		instrDateField.setValue(pay.getInstrumentDate());
		trxDateField.setValue(pay.getDateAcct());
		branchField.setValue(pay.getBranch());
		billNoField.setValue(pay.getReferenceNo());
		invPayAmtField.setValue(pay.getPayAmt());
		bpartnerSearch.setValue(pay.getC_BPartner_ID());
		descField.setValue(pay.getDescription());
		invPayamt = pay.getPayAmt();

		/*
		 * if(!status.equals("DR")) {
		 * 
		 * trxDateField.setReadWrite(false); bankAccField.setEnabled(false);
		 * bpartnerSearch.setReadWrite(false); instrumentField.setEnabled(false);
		 * instrDateField.setReadWrite(false); bankField.setEnabled(false);
		 * branchField.setEnabled(false); billNoField.setEnabled(false);
		 * invPayAmtField.setReadWrite(false); descField.setReadonly(true);
		 * 
		 * }
		 */

		row1 = rows.newRow();
		bFile.setLabel(Msg.getMsg(Env.getCtx(), "FileImportFile"));
		bFile.setSclass("txt-btn");
		bFile.setTooltiptext(Msg.getMsg(Env.getCtx(), "FileImportFileInfo"));
		bFile.setUpload(AdempiereWebUI.getUploadSetting());
		bFile.addEventListener(Events.ON_UPLOAD, this);
		// row1.appendCellChild(bFile,3);

		/*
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

	} // createSelectionPanel

	private Grid totalgrid = new Grid();
	Rows prows1 = totalgrid.newRows();
	Row topRow1 = null;

	private KeyNamePair[] getBankAcc() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_BankAccount_ID,b.name||'-'||accountno as bankAcc from C_BankAccount ba "
				+ " join C_Bank b on (b.C_Bank_ID=ba.C_Bank_ID) " + " where ba.ad_client_id=" + AD_Client_ID
				+ " and ba.AD_Org_ID=" + AD_Org_ID
				// + " and ba.M_Warehouse_ID="+M_Warehouse_ID
				+ " order by bankAcc ";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getPayment() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select ba.C_Payment_ID,ba.documentno " + "  from C_Payment ba " + " where ba.ad_client_id="
				+ AD_Client_ID + " and ba.AD_Org_ID=" + AD_Org_ID + "" + "and ba.docstatus='DR' "
				// + " and ba.M_Warehouse_ID="+M_Warehouse_ID
				+ " order by documentno ";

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
				+ " order by b.name  ";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getDocType() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_DocType_ID,name from C_DocType "
				// + " where docbasetype in ('APP','ARR') and ad_client_id="+AD_Client_ID
				+ " where docbasetype in ('ARR') and ad_client_id=" + AD_Client_ID + " order by name ";

		return DB.getKeyNamePairs(sql, true);
	}

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		this.getChildren().clear();

		m_selectionList.clear();

		// grpSelectionPanel.setStyle("width:98%;position:absolute; top:0%;
		// overflow:auto");
		this.appendChild(grpSelectionPanel);
		this.setTooltiptext("www.sysnova.com");

		Caption c1 = new Caption("Payment");
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);

		Caption title2 = new Caption("Invoice");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:40%; width:97%;left:0%;position:absolute; overflow:auto");
		this.appendChild(grptotalPanel);

		confirmPanel.setStyle("height:30px; width:12.5%;top:90%; position:absolute; right:2%;overflow:auto");
		this.appendChild(confirmPanel);
		this.setBorder("normal");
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

	}

	private void addInvoiceLine(Vector alocline, int sl) {
		int C_Invoice_ID = (Integer) alocline.get(2);
		WNumberEditor actualPayAmtField = (WNumberEditor) alocline.get(3);
		WNumberEditor writeoffamtField = (WNumberEditor) alocline.get(4);
		WNumberEditor overunderamtField = (WNumberEditor) alocline.get(5);
		MInvoice inv = new MInvoice(Env.getCtx(), C_Invoice_ID, null);

		productColRow = productRows.newRow();

		cb = new Checkbox();
		cb.setSelected(true);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		// productColRow.appendChild(cb);

		Vector line = new Vector();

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

		productColRow.appendCellChild(actualPayAmtField.getComponent(), 1);
		productColRow.appendCellChild(overunderamtField.getComponent(), 1);
		overunderamtField.setReadWrite(false);
		// productColRow.appendCellChild(writeoffamtField.getComponent(), 1);

	} // addDisplay

	private BigDecimal getUnAllocatedAmount(int C_Invoice_ID) {
		BigDecimal alloacted = Env.ZERO;

		String sql = " Select abs(sum(al.amount+writeoffamt))" + " from 	C_invoice inv"
				+ " join C_AllocationLine al on (inv.C_Invoice_ID=al.C_invoice_ID)"
				+ " join C_AllocationHdr ah on (ah.C_AllocationHdr_ID=al.C_AllocationHdr_ID)"
				+ " where inv.C_Invoice_ID=" + C_Invoice_ID + " and ah.docstatus in ('CO','CL','DR') "
				+ " and al.C_payment_ID != " + m_C_payment_ID;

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
				+ C_Charge_ID + " and inv.docstatus in ('CO','CL') and inv.isSotrx='N' and inv.isPaid='N'"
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

		if (source == bankAccField) {

			ListItem listItembankAcc = bankAccField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			C_Bank_Account_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				C_Bank_Account_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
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

		} // ===========for attachement
		/*
		 * else if (source == paymentField){
		 * 
		 * ListItem listItembankAcc = paymentField.getSelectedItem(); Object
		 * bankAccFieldvalue =null; KeyNamePair bankAccFieldvalueKeyNamePair = null;
		 * C_payment_ID=0;
		 * 
		 * if (listItembankAcc != null) { bankAccFieldvalueKeyNamePair =
		 * (KeyNamePair)listItembankAcc.getValue(); bankAccFieldvalue=
		 * bankAccFieldvalueKeyNamePair.getKey(); C_payment_ID=Integer.valueOf(
		 * bankAccFieldvalue+"").intValue(); }
		 * 
		 * //================
		 * 
		 * if(C_payment_ID>0) { MPayment pay = new MPayment(Env.getCtx(), C_payment_ID,
		 * null);
		 * 
		 * 
		 * //===bankAccnt bankAccField.removeAllItems(); KeyNamePair[]
		 * bankAccFieldKeyNamePair = getBankAcc();
		 * 
		 * for (int i = 0; i < bankAccFieldKeyNamePair.length; i++) {
		 * bankAccField.appendItem(bankAccFieldKeyNamePair[i].getName(),
		 * bankAccFieldKeyNamePair[i]);
		 * 
		 * bankAccFieldvalue= bankAccFieldKeyNamePair[i].getKey();
		 * C_Bank_Account_ID=Integer.valueOf( bankAccFieldvalue+"").intValue();
		 * 
		 * if(C_Bank_Account_ID ==pay.getC_BankAccount_ID()) {
		 * bankAccField.setSelectedIndex(i); C_Bank_Account_ID=Integer.valueOf(
		 * bankAccFieldvalue+"").intValue();
		 * 
		 * } }
		 * 
		 * //bank list
		 * 
		 * 
		 * 
		 * 
		 * //==payment tender String insType="";
		 * 
		 * String tenderType = pay.getTenderType(); if(tenderType.equals("C")) {
		 * insType="Credit Card";
		 * 
		 * }else if(tenderType.equals("K")) {
		 * 
		 * insType="Check"; }else if(tenderType.equals("A")) {
		 * 
		 * insType="Direct Deposit"; }else if(tenderType.equals("D")) {
		 * 
		 * insType="Direct Debit"; }else if(tenderType.equals("T")) {
		 * 
		 * insType="Account"; }else if(tenderType.equals("X")) {
		 * 
		 * insType="Cash"; }
		 * 
		 * 
		 * instrumentField.removeAllItems();
		 * 
		 * KeyNamePair[] refNamePair = getRef();
		 * 
		 * for (int i = 0; i < refNamePair.length; i++) {
		 * instrumentField.appendItem(refNamePair[i].getName(), refNamePair[i]);
		 * 
		 * bankAccFieldvalue= refNamePair[i].getKey(); ad_ref_List_ID=Integer.valueOf(
		 * bankAccFieldvalue+"").intValue(); MRefList ref = new MRefList(Env.getCtx(),
		 * ad_ref_List_ID, null);
		 * 
		 * if(ad_ref_List_ID>0 && ref.getValue().equals(pay.getTenderType()) ) {
		 * instrumentField.setSelectedIndex(i); ad_ref_List_ID=Integer.valueOf(
		 * bankAccFieldvalue+"").intValue(); } }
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
		 * instrumentField.appendItem(shiftPair[i].getName(), shiftPair[i]);
		 * 
		 * String type =shiftPair[i].getName();
		 * 
		 * if(type.equals(insType)) { instrumentField.setSelectedIndex(i); tenderno=
		 * Integer.valueOf(shiftPair[i].getKey()).intValue(); } } //block end
		 * //=================
		 * 
		 * instrDateField.setValue(pay.getInstrumentDate());
		 * trxDateField.setValue(pay.getDateAcct());
		 * branchField.setValue(pay.getBranch());
		 * 
		 * bankField.removeAllItems(); bankField.setRows(1);
		 * bankField.setMold("select"); KeyNamePair[] bankFieldKeyNamePair = getBank();
		 * 
		 * for (int i = 0; i < bankFieldKeyNamePair.length; i++) {
		 * bankField.appendItem(bankFieldKeyNamePair[i].getName(),
		 * bankFieldKeyNamePair[i]);
		 * 
		 * bankAccFieldvalue= bankFieldKeyNamePair[i].getKey();
		 * C_bank_ID=Integer.valueOf( bankAccFieldvalue+"").intValue();
		 * 
		 * if(C_bank_ID==pay.getC_Bank_ID()) { bankField.setSelectedIndex(i);
		 * C_bank_ID=Integer.valueOf( bankAccFieldvalue+"").intValue(); } }
		 * 
		 * billNoField.setValue(pay.getReferenceNo());
		 * invPayAmtField.setValue(pay.getPayAmt());
		 * bpartnerSearch.setValue(pay.getC_BPartner_ID());
		 * descField.setValue(pay.getDescription()); invPayamt = pay.getPayAmt();
		 * 
		 * 
		 * }else { bankAccField.removeAllItems(); instrumentField.removeAllItems();
		 * instrDateField.setValue(null); trxDateField.setValue(null);
		 * branchField.setValue(null); bankField.removeAllItems();
		 * billNoField.setValue(null); invPayAmtField.setValue(null);//Env.ZERO);
		 * descField.setValue(null); invPayamt=Env.ZERO; m_C_BPartner_ID=0;
		 * C_Bank_Account_ID=0; C_bank_ID=0; tenderno=0; ad_ref_List_ID=0;
		 * 
		 * 
		 * }
		 * 
		 * 
		 * 
		 * //=====================
		 * 
		 * 
		 * 
		 * 
		 * 
		 * 
		 * 
		 * }//===========for attachement
		 * 
		 */

		else if (e instanceof UploadEvent) {
			UploadEvent ue = (UploadEvent) e;
			processUploadMedia(ue.getMedia());

		}
		// end
		else if (source == chequeBookField) {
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
			bankAccField.removeAllItems();
			KeyNamePair[] bankAccFieldKeyNamePair = getBankAcc();
			for (int i = 0; i < bankAccFieldKeyNamePair.length; i++) {
				bankAccField.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);
			}

			if (ad_ref_List_ID > 0) {
				MRefList ref = new MRefList(Env.getCtx(), ad_ref_List_ID, null);
				if (ref.getName().toLowerCase().equals("cheque")) {
					chequeBookField.setEnabled(true);
					chequeBookPagesField.setEnabled(true);
				}

				chequeBookField.removeAllItems();
				chequeBookPagesField.removeAllItems();
				T_ChequeBook_ID = 0;
				T_ChequeBookPages_ID = 0;
				if (ref.getName().toLowerCase().equals("cheque")) {
					chequeBookField.setEnabled(true);
					chequeBookPagesField.setEnabled(true);
				}
			}

			/*
			 * ListItem listItembankAcc = instrumentField.getSelectedItem(); Object
			 * bankAccFieldvalue =null; KeyNamePair bankAccFieldvalueKeyNamePair = null;
			 * tenderno=0;
			 * 
			 * if (listItembankAcc != null) { bankAccFieldvalueKeyNamePair =
			 * (KeyNamePair)listItembankAcc.getValue(); bankAccFieldvalue=
			 * bankAccFieldvalueKeyNamePair.getKey(); tenderno=Integer.valueOf(
			 * bankAccFieldvalue+"").intValue(); }
			 */

		} else if (source == branchField) {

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

			ListItem listItemDoc = DocField.getSelectedItem();
			Object DocFieldvalue = null;
			KeyNamePair DocFieldvalueKeyNamePair = null;
			C_DocType_ID = 0;

			if (listItemDoc != null) {
				DocFieldvalueKeyNamePair = (KeyNamePair) listItemDoc.getValue();
				DocFieldvalue = DocFieldvalueKeyNamePair.getKey();
				C_DocType_ID = Integer.valueOf(DocFieldvalue + "").intValue();
			}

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
			dispose();

			// SessionManager.getAppDesktop().closeActiveWindow();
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

			dataList.clear();

			if (AD_Org_ID <= 0) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Please Enter Organization.");
				return;
			}

			if (m_C_payment_ID <= 0) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Please Select Payment.");
				return;
			}

			String branch = branchField.getValue() + "";

			if (C_Bank_Account_ID <= 0) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Please Enter Bank Account.");
				return;
			}

			if (branch != null && !branch.isEmpty() && !branch.isBlank()) {

			} else {
				// FDialog.error(m_WindowNo, this, "FillMandatory", "Please Enter Branch.");
				// return;
			}

			if (C_DocType_ID <= 0) {

			}

			if (C_bank_ID <= 0) {
				// FDialog.error(m_WindowNo, this, "FillMandatory", "Please Select Bank .");
				// return;

			}

			if (trxDateField.getValue() == null) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Please Enter Payment Date .");
				return;
			}

			Timestamp DateAcct = (Timestamp) trxDateField.getValue();

			String isPeriodOpen1 = isPeriodOpen(DateAcct);
			if (isPeriodOpen1 != null && !isPeriodOpen1.equals("")) {
				isPeriodOpen1 = "Period for Payment Date is not opened yet,Can not continue. <br>" + isPeriodOpen1;
				FDialog.error(m_WindowNo, this, "Error", isPeriodOpen1);
				return;
			}
			invPayamt = (BigDecimal) invPayAmtField.getValue();
			if (invPayamt.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Payment amount must be greater than zero.");
				return;

			}

			if (ad_ref_List_ID <= 0) {

				FDialog.error(m_WindowNo, this, "FillMandatory", "Select Instrument type .");
				return;
			}
			Timestamp instruDate = (Timestamp) instrDateField.getValue();
			MRefList ref = new MRefList(Env.getCtx(), ad_ref_List_ID, null);
			if (ref.getName().toLowerCase().equals("cheque") || ref.getName().toLowerCase().equals("check")) {

				if (instruDate == null) {
					FDialog.error(m_WindowNo, this, "FillMandatory", "Select Instrument Date.");
					return;

				}

				if (instruDate.before(DateAcct)) {
					FDialog.error(m_WindowNo, this, "FillMandatory", "Instrument Date should be after payment date .");
					return;

				}

			}

			if (ref.getName().toLowerCase().equals("cheque")) {
				if (T_ChequeBookPages_ID <= 0) {
					FDialog.error(m_WindowNo, this, "FillMandatory", "Select Cheque No.");
					return;
				}
			}

			if (m_C_BPartner_ID <= 0) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Select business partner .");
				return;

			}
			String desc = descField.getValue();
			String ReferenceNo = billNoField.getValue();
			String Branch = branchField.getValue();

			// ===save list
			Vector line1 = new Vector();
			line1.add(m_C_BPartner_ID);
			line1.add(DateAcct);
			line1.add(C_Bank_Account_ID);
			line1.add(desc);
			line1.add(invPayamt);
			line1.add(ref.getValue());
			line1.add(ReferenceNo);
			line1.add(C_bank_ID);
			line1.add(Branch);
			line1.add(instruDate);
			//line1.add(T_ChequeBookPages_ID);
			line1.add(allocationLineList);

			dataList = line1;

			//saveDRAlloc();

			dispose();
			/*
			 * BigDecimal payAmount=Env.ZERO; if(payAmtField.getValue() !=null){
			 * payAmount=(BigDecimal)payAmtField.getValue(); if(
			 * payAmount.compareTo(Env.ZERO) <= 0){ FDialog.error(m_WindowNo, this,
			 * "FillMandatory", "Payment amount must be greater than zero."); return; } }
			 * else{ FDialog.error(m_WindowNo, this, "FillMandatory",
			 * "Please give valid payment amount."); return;
			 * 
			 * }
			 * 
			 * boolean is_selected=false;
			 * 
			 * MBankAccount bc=new MBankAccount(Env.getCtx(),C_Bank_Account_ID,null);
			 * 
			 * MDocType doc=new MDocType(Env.getCtx(),C_DocType_ID,null);
			 * 
			 * String givenMovementList_msg="<b><font size=1> Confirm Invoice </font></b>";
			 * givenMovementList_msg=givenMovementList_msg+"<br>" + "<table border='1'>" +
			 * "<tr BGCOLOR='#C0C0C0'>" + "<td><font size=1>Bank Account</font></td>"+
			 * "<td><font size=1>"+bc.getAccountNo()+"</font></td>"+
			 * "<td><font size=1>Documet Type</font></td>"+
			 * "<td colspan=2><font size=1>"+doc.getName()+"</font></td>" +
			 * "<td><font size=1>Trx Date </font></td>"+
			 * "<td><font size=1>"+DateAcct+"</font></td>" + "</tr>" ;
			 * 
			 * givenMovementList_msg=givenMovementList_msg+ "<tr BGCOLOR='#339999'>" +
			 * "<td ><font size=1>Inv Docno</font></td>" +
			 * "<td ><font size=1>Inv Amount</font></td>" +
			 * "<td  ><font size=1>Paid Amount</font></td>" +
			 * "<td ><font size=1>Writeoff Amount</font></td>" ;
			 * 
			 * BigDecimal grandTotal=Env.ZERO; BigDecimal totalwrtOff=Env.ZERO;
			 * 
			 * for(int i=0;i<invList.size();i++){ if
			 * (isSelectionSelected(m_selectionList.get(i))) { is_selected=true; Vector
			 * line=(Vector)invList.get(i); int invID=(Integer)line.get(0);
			 * 
			 * WNumberEditor payAmt=(WNumberEditor)line.get(1); WNumberEditor
			 * writeAmt=(WNumberEditor)line.get(2); BigDecimal
			 * payamt=(BigDecimal)payAmt.getValue(); BigDecimal
			 * writeOffAmt=(BigDecimal)writeAmt.getValue();
			 * grandTotal=grandTotal.add(payamt); totalwrtOff=totalwrtOff.add(writeOffAmt);
			 * MInvoice inv=new MInvoice(Env.getCtx(),invID,null);
			 * 
			 * BigDecimal totalPayAmt=payamt.add(writeOffAmt);
			 * 
			 * BigDecimal
			 * ununallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
			 * 
			 * int invOrg_id=invOrgCheckWithGivenOrg(invID); MOrg org=new
			 * MOrg(Env.getCtx(),inv.getAD_Org_ID(),null);
			 * 
			 * if(invOrg_id <= 0){ FDialog.error(m_WindowNo,
			 * "Invoice Org is not matched with given Org or it's child org.</br> Invoice No : "
			 * +inv.getDocumentNo()+"</br> Invoice Org : "+org.getName()); return; }
			 * 
			 * if(payamt.compareTo(Env.ZERO)<=0) { FDialog.error(m_WindowNo, this, "Error",
			 * "Paid amount can not be equal or less than zero for invoice : "+inv.
			 * getDocumentNo()); return; } /*if(writeOffAmt.compareTo(Env.ZERO)<0) {
			 * FDialog.error(m_WindowNo, this, "Error",
			 * "Write Off amount can not be less than zero for invoice : "+inv.getDocumentNo
			 * ()); return; }//block if((writeOffAmt.abs()).compareTo(Env.ONE)>0) {
			 * FDialog.error(m_WindowNo, this, "Error",
			 * "Write Off amount should be less than one for invoice : "+inv.getDocumentNo()
			 * ); return; } if(totalPayAmt.compareTo(ununallocatedAmt)>0) {
			 * //FDialog.error(m_WindowNo, this, "Error",
			 * "Sum of Paid amount and Writeoff amount can not be greater than unallocated amount for invoice : "
			 * +inv.getDocumentNo()); //return; } if(doc.getDocBaseType().equals("ARR") &&
			 * inv.isSOTrx() == false ){ FDialog.error(m_WindowNo,
			 * "Purchase Invoice not allowed in AR Receipt."+inv.getDocumentNo()); return; }
			 * if(doc.getDocBaseType().equals("APP") && inv.isSOTrx() == true ){
			 * FDialog.error(m_WindowNo,
			 * "Sales Invoice not allowed in AP Payment."+inv.getDocumentNo()); return; }
			 * 
			 * givenMovementList_msg=givenMovementList_msg+"" + "<tr>" +
			 * "<td BGCOLOR='#87AFC7'><font size=-2>"+inv.getDocumentNo()+"</font></td>" +
			 * "<td BGCOLOR='#FFFF00'><font size=-2>"+inv.getGrandTotal()+"</font></td>" +
			 * "<td BGCOLOR='#FFFF00'><font size=-2>"+payamt+"</font></td>" +
			 * "<td BGCOLOR='#FFFF00'><font size=-2>"+writeOffAmt+"</font></td>" + "</tr>" ;
			 * } }
			 * 
			 * if(!is_selected){ FDialog.error(m_WindowNo, this, "FillMandatory",
			 * "No Line is selected."); return; }
			 * 
			 * if(grandTotal.compareTo(payAmount)>0) { FDialog.error(m_WindowNo, this,
			 * "Error",
			 * "Payment amount can not be less than total Paid amount of all Invoice.");
			 * return; } givenMovementList_msg=givenMovementList_msg+
			 * "<tr BGCOLOR='#C0C0C0'><td><font size=1.5>Grand Total : </font></td>" +
			 * "<td colspan=2 align=right><font size=1.5>"+grandTotal+"</font></td>" +
			 * "<td align=right><font size=1.5>"+totalwrtOff+"</font></td>" +
			 * 
			 * "</tr>";
			 * 
			 * givenMovementList_msg=givenMovementList_msg+"</table><table>"; /* boolean
			 * ask=FDialog.ask(m_WindowNo, this, givenMovementList_msg ); if(ask){
			 * payment_Save(); } else{ return; }
			 * 
			 * try { FDialog.ask(m_WindowNo, this,"Save Confirmation",
			 * "Do you want to Save Payment?", new Callback<Boolean>() {
			 * 
			 * @Override public void onCallback(Boolean result) { if(result) { try {
			 * payment_Save(); } catch (Exception e) { // TODO: handle exception } } } }); }
			 * catch (Exception e1) { // TODO: handle exception }
			 */
		}

		catch (Exception e1) {
			e1.printStackTrace();
		}

	}

	private void saveDRAlloc() {
		try {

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
					MPayment pay = new MPayment(Env.getCtx(), m_C_payment_ID, get_TrxName());
					pay.setPayAmt(invPayamt);
					 
					boolean isSaveSO = pay.save();
					paymentId = pay.get_ID();

					if (!isSaveSO) {
						isCommit = false;
						info = info + "\n<font color=red size=3>Error : Payment not saved.<font>";
					}

					// ==============================
					for (int i = 0; i < allocationLineList.size(); i++) {
						Vector alocline = (Vector) allocationLineList.get(i);

						int allocline_ID = (Integer) alocline.get(1);
						int C_Invoice_ID = (Integer) alocline.get(2);
						WNumberEditor actualPayAmtField = (WNumberEditor) alocline.get(3);
						WNumberEditor writeoffamtField = (WNumberEditor) alocline.get(4);
						WNumberEditor overunderamtField = (WNumberEditor) alocline.get(5);

						BigDecimal amt = (BigDecimal) actualPayAmtField.getValue();
						BigDecimal overUnderPayAmt = (BigDecimal) overunderamtField.getValue();

						MAllocationLine aLine = new MAllocationLine(Env.getCtx(), allocline_ID, get_TrxName());
						aLine.setAmount(amt.negate());
						aLine.setOverUnderAmt(overUnderPayAmt.negate());

						if (!aLine.save()) {
							isCommit = false;
							info = info + "\n<font color=red size=3>Error : AllocationLine not updated.<font>";
						}
					}
					// =========================

					if (isCommit != false) {
						/// trx.getConnection().commit();
						trx.commit();
						// info=info+" Payment Document No : "+paymentDocNo_str_All;
						// info="<font color=blue face=verdana>Make sure your printer is
						// ready.</font><br><font size=2 face=verdana>"+info+"</n>";
						//// SessionManager.getAppDesktop().closeActiveWindow();
						// FDialog.info(m_WindowNo, this,"Payment Document no : "+paymentDocNo_str_All+"
						// is saved Successfully.");
						// clearAll();

					} else {
						FDialog.info(m_WindowNo, this, "Payment not saved.Please try Again. <br>" + info);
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
						FDialog.info(m_WindowNo, this, "Payment not saved.Please try Again.");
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
				FDialog.info(m_WindowNo, this, "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>");
			}

		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.info(m_WindowNo, this, "Payment not saved.Please try Again.");
		} finally {
			if (trx != null) {
				trx.close();
				trx = null;
			}
		}

	}

	int paymentId = 0;
	int print_ID = 0;

	private void payment_Save() {
		try {
			if (AD_Org_ID == 0) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Please Enter Organization.");
				return;
			}

			if (trxDateField.getValue() == null) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Please Enter Transaction Date .");
				return;
			}

			Timestamp DateAcct = (Timestamp) trxDateField.getValue();

			String isPeriodOpen1 = isPeriodOpen(DateAcct);
			if (isPeriodOpen1 != null && !isPeriodOpen1.equals("")) {
				isPeriodOpen1 = "Period for Transaction Date is not opened yet,Can not continue. <br>" + isPeriodOpen1;
				FDialog.error(m_WindowNo, this, "Error", isPeriodOpen1);
				return;
			}
			if (invPayamt.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Payment amount must be greater than zero.");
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

					if (tenderno == 1) {
						TenderType = "K";
					}
					if (tenderno == 2) {
						TenderType = "C";
					}
					if (tenderno == 3) {
						TenderType = "A";
					}
					if (tenderno == 4) {
						TenderType = "D";
					}
					if (tenderno == 5) {
						TenderType = "T";
					}
					if (tenderno == 6) {
						TenderType = "X";
					}

					String desc = descField.getValue();
					String ReferenceNo = billNoField.getValue();
					String Branch = branchField.getValue();
					MRefList ref = new MRefList(Env.getCtx(), ad_ref_List_ID, null);

					boolean IsReceipt = true;

					MPaymentExt pay = new MPaymentExt(Env.getCtx(), C_payment_ID, get_TrxName());
					pay.setAD_Org_ID(AD_Org_ID);
					pay.setIsReceipt(IsReceipt);

					if (m_C_BPartner_ID > 0)
						pay.setC_BPartner_ID(m_C_BPartner_ID);
					// pay.setDocStatus(pay.DOCSTATUS_Drafted);
					// pay.setDocAction(pay.DOCACTION_Complete);
					pay.setDateAcct(DateAcct);
					pay.setDateTrx(DateAcct);
					if (C_Activity_ID > 0)
						pay.setC_Activity_ID(C_Activity_ID);
					if (C_Bank_Account_ID > 0)
						pay.setC_BankAccount_ID(C_Bank_Account_ID);
					// pay.setAD_OrgTrx_ID(AD_TrxOrg_ID);
					pay.setDescription(desc);
					pay.setC_Currency_ID(322); // BDT
					pay.setPayAmt(invPayamt);
					pay.setTenderType(ref.getValue());// TenderType);
					pay.setReferenceNo(ReferenceNo);
					pay.setC_Bank_ID(C_bank_ID);
					pay.setBranch(Branch);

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

					/*
					 * if(m_attachment !=null) { m_attachment.setRecord_ID(pay.getC_Payment_ID());
					 * if(!m_attachment.save()) { isCommit = false;
					 * info="Error :Attachment Not Saved"; }else { m_attachment=null; } }else {
					 * //m_attachment.delete(true); //m_attachment = null; }
					 */

					boolean isProcessed = false;
					if (isCommit != false) {
						isProcessed = pay.processIt(pay.DOCACTION_Prepare);
						if (isProcessed && isCommit != false) {
							// pay.setDocStatus("CO");
							boolean isInvSave = pay.save();
							if (!isInvSave) {
								isCommit = false;
								info = info + "\n<font color=red size=3>Error : Payment  Not Saved.\n";
							}
						} else {
							isCommit = false;
							info = info + "\n<font color=red size=3>Error : Payment :" + pay.getDocumentNo()
									+ " Not Completed.\n";
						}

					}

					if (isCommit != false) {
						/// trx.getConnection().commit();
						trx.commit();
						info = info + " Payment Document No : " + paymentDocNo_str_All;
						info = "<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"
								+ info + "</n>";
						// SessionManager.getAppDesktop().closeActiveWindow();
						FDialog.info(m_WindowNo, this,
								"Payment Document no : " + paymentDocNo_str_All + " is saved Successfully.");
						clearAll();

					} else {
						FDialog.info(m_WindowNo, this, "Payment not saved.Please try Again. <br>" + info);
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
						FDialog.info(m_WindowNo, this, "Payment not saved.Please try Again.");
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
				FDialog.info(m_WindowNo, this, "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>");
			}

		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.info(m_WindowNo, this, "Payment not saved.Please try Again.");
		} finally {
			if (trx != null) {
				trx.close();
				trx = null;
			}
		}
	}

	private void clearAll() {

		bankAccField.removeAllItems();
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
		C_Bank_Account_ID = 0;
		C_bank_ID = 0;
		tenderno = 0;
		bpartnerSearch.setValue(null);
		ad_ref_List_ID = 0;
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
		 */
		// invPayAmtField.setValue(Env.ZERO);
		// invField.getComponent().getTextbox().setFocus(true);
		/*
		 * bankAccField.clearSelection(); DocField.clearSelection();
		 * C_Bank_Account_ID=0; C_DocType_ID=0;
		 */
	}

	private void cmd_selection(Object source) {
		/*
		 * if(source == aitField){
		 * 
		 * if(isSelectionSelected(vatField)){ FDialog.info(m_WindowNo, this,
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
		 * if(isSelectionSelected(aitField)){ FDialog.info(m_WindowNo, this,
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
			hm.clear();
			BigDecimal totalPayment = Env.ZERO;
			BigDecimal actpayamt = Env.ZERO;
			if (actualPayAmtField.getValue() != null)
				actpayamt = (BigDecimal) actualPayAmtField.getValue();

			for (int i = 0; i < m_selectionList.size(); i++) {
				Checkbox cb = (Checkbox) m_selectionList.get(i);
				cb.setSelected(isSelectionSelected(allSelectField));

				if (isSelectionSelected(m_selectionList.get(i))) {
					boolean selected = isSelectionSelected(m_selectionList.get(i));

					Vector invLine = (Vector) invList.get(i);
					int invID = (Integer) invLine.get(0);
					WNumberEditor payAmt = (WNumberEditor) invLine.get(1);
					WNumberEditor writeAmt = (WNumberEditor) invLine.get(2);
					WNumberEditor overUnderPayment = (WNumberEditor) invLine.get(3);

					payAmt.setReadWrite(selected);
					writeAmt.setReadWrite(selected);
					// overUnderPayment.setReadWrite(selected);

					MInvoice inv = new MInvoice(Env.getCtx(), invID, null);
					BigDecimal unallocatedAmt = inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));

					if (actpayamt.compareTo(Env.ZERO) <= 0) {
						// payAmt.setValue(Env.ZERO);
					} else {
						BigDecimal actpayamt1 = actpayamt.subtract(unallocatedAmt);
						if (actpayamt1.compareTo(Env.ZERO) <= 0) {
							payAmt.setValue(actpayamt);
							BigDecimal overUnderPayAmt = unallocatedAmt.subtract(actpayamt);
							overUnderPayment.setValue(overUnderPayAmt);
							if (overUnderPayAmt.compareTo(Env.ZERO) > 0 && overUnderPayAmt.compareTo(Env.ONE) < 0) {
								writeAmt.setValue(overUnderPayAmt);
							}
						} else {
							payAmt.setValue(unallocatedAmt);
							overUnderPayment.setValue(Env.ZERO);
							writeAmt.setValue(Env.ZERO);
						}
					}

					actpayamt = actpayamt.subtract(unallocatedAmt);

					BigDecimal payamt = Env.ZERO;

					if (payAmt.getValue() != null)
						payamt = (BigDecimal) payAmt.getValue();

					totalPayment = totalPayment.add(payamt);

					// MInvoice inv=new MInvoice(Env.getCtx(),invID,null);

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
				} else {
					Vector invLine = (Vector) invList.get(i);
					int invID = (Integer) invLine.get(0);
					WNumberEditor payAmt = (WNumberEditor) invLine.get(1);
					WNumberEditor writeAmt = (WNumberEditor) invLine.get(2);
					payAmt.setReadWrite(false);
					writeAmt.setReadWrite(false);
				}
			}

			payAmtField.setValue(totalPayment);

		} else {
			hm.clear();
			BigDecimal totalPayment = Env.ZERO;
			BigDecimal actpayamt = Env.ZERO;
			if (actualPayAmtField.getValue() != null)
				actpayamt = (BigDecimal) actualPayAmtField.getValue();

			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					boolean selected = isSelectionSelected(m_selectionList.get(i));

					Vector invLine = (Vector) invList.get(i);
					int invID = (Integer) invLine.get(0);
					WNumberEditor payAmt = (WNumberEditor) invLine.get(1);
					WNumberEditor writeAmt = (WNumberEditor) invLine.get(2);
					WNumberEditor overUnderPayment = (WNumberEditor) invLine.get(3);

					payAmt.setReadWrite(selected);
					writeAmt.setReadWrite(selected);
					// overUnderPayment.setReadWrite(selected);

					MInvoice inv = new MInvoice(Env.getCtx(), invID, null);
					BigDecimal unallocatedAmt = inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));

					if (actpayamt.compareTo(Env.ZERO) <= 0) {
						// payAmt.setValue(Env.ZERO);
					} else {
						BigDecimal actpayamt1 = actpayamt.subtract(unallocatedAmt);
						if (actpayamt1.compareTo(Env.ZERO) <= 0) {
							payAmt.setValue(actpayamt);
							BigDecimal overUnderPayAmt = unallocatedAmt.subtract(actpayamt);
							overUnderPayment.setValue(overUnderPayAmt);
							if (overUnderPayAmt.compareTo(Env.ZERO) > 0 && overUnderPayAmt.compareTo(Env.ONE) < 0) {
								writeAmt.setValue(overUnderPayAmt);
							}
						} else {
							payAmt.setValue(unallocatedAmt);
							overUnderPayment.setValue(Env.ZERO);
							writeAmt.setValue(Env.ZERO);
						}
					}

					actpayamt = actpayamt.subtract(unallocatedAmt);

					BigDecimal payamt = Env.ZERO;

					if (payAmt.getValue() != null)
						payamt = (BigDecimal) payAmt.getValue();

					totalPayment = totalPayment.add(payamt);

					// MInvoice inv=new MInvoice(Env.getCtx(),invID,null);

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
				} else {
					Vector invLine = (Vector) invList.get(i);
					int invID = (Integer) invLine.get(0);
					WNumberEditor payAmt = (WNumberEditor) invLine.get(1);
					WNumberEditor writeAmt = (WNumberEditor) invLine.get(2);
					WNumberEditor overUnderPayment = (WNumberEditor) invLine.get(3);
					payAmt.setReadWrite(false);
					writeAmt.setReadWrite(false);
					overUnderPayment.setReadWrite(false);
				}
			}

			payAmtField.setValue(totalPayment);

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
		Object source = e.getSource();

		if (((String) name).equals("AD_Org_ID")) {
			if (value != "") {
				AD_Org_ID = Integer.parseInt(("" + value));
			} else {
				AD_Org_ID = 0;
			}

		}
		else if(name.equals("actualPayAmtField")) {
			
			BigDecimal totalpayamt = Env.ZERO;
			
			for (int i = 0; i < allocationLineList.size(); i++) {
				Vector alocline = (Vector) allocationLineList.get(i);

				int allocline_ID = (Integer) alocline.get(1);
				int C_Invoice_ID = (Integer) alocline.get(2);
				WNumberEditor actualPayAmtField = (WNumberEditor) alocline.get(3);
				WNumberEditor writeoffamtField = (WNumberEditor) alocline.get(4);
				WNumberEditor overunderamtField = (WNumberEditor) alocline.get(5);

				BigDecimal amt = (BigDecimal) actualPayAmtField.getValue();
				totalpayamt=totalpayamt.add(amt);
				
				if(source == actualPayAmtField ) {
					
					MInvoice inv = new MInvoice(Env.getCtx(), C_Invoice_ID, null);
					BigDecimal unallocatedAmt = inv.getGrandTotal().subtract(getUnAllocatedAmount(C_Invoice_ID));
					BigDecimal overUnderPayAmt = unallocatedAmt.subtract(amt);
					overunderamtField.setValue(overUnderPayAmt);
				}				
			}
			invPayAmtField.setValue(totalpayamt);
		}
		else if (name.equals("C_BPartner_ID")) {
			if (value != null) {
				bpartnerField.setValue(value);
				m_C_BPartner_ID = ((Integer) value).intValue();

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
			} else {
				bpartnerField.setValue(value);
				m_C_BPartner_ID = 0;
			}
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
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement)) {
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
		// m_attachment = new MAttachment (Env.getCtx(), 335, 0, null);
		// m_attachment.addEntry(fileName, getMediaData(media));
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

	private KeyNamePair[] getRef() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select ls.AD_Ref_List_ID, ls.name " + " from AD_Ref_List ls "
				+ "join AD_Reference ref on(ref.AD_Reference_ID=ls.AD_Reference_ID) "
				+ "  where  ls.AD_Reference_ID=214 and ls.isactive ='Y' ";
		// + " and ba.M_Warehouse_ID="+M_Warehouse_ID
		// + " order by bankAcc ";

		return DB.getKeyNamePairs(sql, true);
	}

	Vector dataList = new Vector();

	public Vector getList() {
		return dataList; // lineMap;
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

	private KeyNamePair[] getChequeBook(int Bank_Account_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select ls.T_ChequeBook_ID, ls.name " + " from T_ChequeBook ls "
				+ "  where  ls.isactive ='Y' and ls.C_BankAccount_ID = " + Bank_Account_ID + " order by ls.name ";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getChequeBookPages(int ChequeBook_ID, int ChequeBookPages_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select ls.T_ChequeBookPages_ID, ls.name " + " from T_ChequeBookPages ls "
				+ "  where  ls.isactive ='Y'  and T_ChequeBook_ID = " + ChequeBook_ID + " and isPaid ='N' " + "  union "
				+ " Select ls.T_ChequeBookPages_ID, ls.name " + " from T_ChequeBookPages ls "
				+ "  where  ls.isactive ='Y'  and T_ChequeBook_ID = " + ChequeBook_ID
				+ " and ls.T_ChequeBookPages_ID = " + ChequeBookPages_ID + " order by name ";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getChequeBookPages(int ChequeBook_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select ls.T_ChequeBookPages_ID, ls.name " + " from T_ChequeBookPages ls "
				+ "  where  ls.isactive ='Y'  and T_ChequeBook_ID = " + ChequeBook_ID + " and isPaid ='N' "
				+ " order by ls.name ";

		return DB.getKeyNamePairs(sql, true);
	}
}
