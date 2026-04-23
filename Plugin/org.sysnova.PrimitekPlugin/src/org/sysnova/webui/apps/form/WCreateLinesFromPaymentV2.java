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

import static org.compiere.model.SystemIDs.COLUMN_C_BANKSTATEMENT_C_BANKACCOUNT_ID;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Time;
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
import org.adempiere.webui.editor.WStringEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
//import org.adempiere.webui.event.ValueChangeEvent;
//import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MAttachment;
import org.compiere.model.MBPartner;
import org.compiere.model.MBankAccount;
import org.compiere.model.MBankStatement;
import org.compiere.model.MColumn;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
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
import org.zkoss.zul.Div;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Radio;
/*
 * Author: Ayesha
 * 
 * WCreateLinesFromBS -- CreateLinesFrom Bank Statement Showing Payment list
 */

public class WCreateLinesFromPaymentV2 extends Window implements EventListener, ValueChangeListener {

	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WCreateLinesFromPaymentV2.class);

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

	private Checkbox allSelectField = new Checkbox();

	boolean isAtLeastOneSelected;
	HashMap hm = new HashMap();

	protected Label bankAccountLabel = new Label();
	protected WTableDirEditor bankAccountField;

	protected Label documentNoLabel = new Label(Msg.translate(Env.getCtx(), "DocumentNo"));
	protected WStringEditor documentNoField = new WStringEditor();

	protected Label documentTypeLabel = new Label();
	protected WTableDirEditor documentTypeField;

	protected Label authorizationLabel = new Label();
	protected WStringEditor authorizationField = new WStringEditor();

	protected Label tenderTypeLabel = new Label();
	protected WTableDirEditor tenderTypeField;

	protected Label amtFromLabel = new Label(Msg.translate(Env.getCtx(), "PayAmt"));
	protected WNumberEditor amtFromField = new WNumberEditor("AmtFrom", false, false, true, DisplayType.Amount,
			Msg.translate(Env.getCtx(), "AmtFrom"));
	protected Label amtToLabel = new Label("-");
	protected WNumberEditor amtToField = new WNumberEditor("AmtTo", false, false, true, DisplayType.Amount,
			Msg.translate(Env.getCtx(), "AmtTo"));

	protected Label BPartner_idLabel = new Label(Msg.translate(Env.getCtx(), "BPartner"));
	protected WSearchEditor bPartnerLookup;

	protected Label dateFromLabel = new Label(Msg.translate(Env.getCtx(), "DateTrx"));
	protected WDateEditor dateFromField = new WDateEditor("DateFrom", false, false, true,
			Msg.translate(Env.getCtx(), "DateFrom"));
	protected Label dateToLabel = new Label("-");
	protected WDateEditor dateToField = new WDateEditor("DateTo", false, false, true,
			Msg.translate(Env.getCtx(), "DateTo"));

	int m_C_BankAccount_ID = 0;
	int m_WindowNo = 0;
	int AD_Client_ID = 0;
	int statusID = 0;

	String m_selectedIDList = "";

	Button refreshButton = new Button();

	protected Label reconDateLabel = new Label("Reconciliation Date");
	protected WDateEditor reconDateField = new WDateEditor("reconDate", false, false, true,
			Msg.translate(Env.getCtx(), "reconDate"));

	Timestamp m_datetrx = null;

	protected Label collecLabel = new Label("Collection No");
	protected Textbox collecField = new Textbox();
	int T_PrimaryCollectionBPLine_ID = 0;
	DecimalFormat df = new DecimalFormat("#,###.##");
	Timestamp m_fileterdate = null;
	/////////////////////////////////////////////////////////////
	private Groupbox grpTotal = new Groupbox();
	Panel TotalListPanel = new Panel();

	Grid TotalLayout = new Grid();
	Rows TotalRows = TotalLayout.newRows();
	Row TotalRow = null;
	BigDecimal totalAmt = Env.ZERO;

	private Label TotalLabel = new Label("Total");
	private Label TotalField = new Label();
	private int m_AD_Org_ID = 0;
	/////////////////////////////////////////////////////////////

	public WCreateLinesFromPaymentV2() {

	}

	public WCreateLinesFromPaymentV2(int window_no, int C_BankAccount_ID, String selectedIDList, Timestamp datetrx,
			Timestamp fileterdate, int AD_Org_ID) {
		m_WindowNo = window_no;
		m_C_BankAccount_ID = C_BankAccount_ID;
		m_selectedIDList = selectedIDList;
		m_datetrx = datetrx;
		m_fileterdate = fileterdate;
		m_AD_Org_ID = AD_Org_ID;
		initForm();
		this.setHeight("93%");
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
			AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");

			dynParameter();

			int StatusID = getStatusID();

			createMainPanel();
			createSelectionPanel();
			loadBankAccount();
			addtotalpanel();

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

		int AD_Column_ID = 4917; // C_BankStatement.C_BankAccount_ID
		MLookup lookup = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.TableDir);
		bankAccountField = new WTableDirEditor("C_BankAccount_ID", true, false, true, lookup);
		// Set Default
		bankAccountField.setValue(Integer.valueOf(m_C_BankAccount_ID));
		// initial Loading
		authorizationField = new WStringEditor("authorization", false, false, true, 10, 30, null, null);
		authorizationField.getComponent().addEventListener(Events.ON_CHANGE, this);

		lookup = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0,
				MColumn.getColumn_ID(MPayment.Table_Name, MPayment.COLUMNNAME_C_DocType_ID), DisplayType.TableDir);
		documentTypeField = new WTableDirEditor(MPayment.COLUMNNAME_C_DocType_ID, false, false, true, lookup);
		documentTypeField.getComponent().addEventListener(Events.ON_CHANGE, this);

		lookup = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0,
				MColumn.getColumn_ID(MPayment.Table_Name, MPayment.COLUMNNAME_TenderType), DisplayType.List);
		tenderTypeField = new WTableDirEditor(MPayment.COLUMNNAME_TenderType, false, false, true, lookup);
		tenderTypeField.getComponent().addEventListener(Events.ON_CHANGE, this);

		lookup = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 3499, DisplayType.Search);
		bPartnerLookup = new WSearchEditor("C_BPartner_ID", false, false, true, lookup);

		Timestamp date = Env.getContextAsDate(Env.getCtx(), m_WindowNo, MBankStatement.COLUMNNAME_StatementDate);
		dateToField.setValue(date);

		df.setMaximumFractionDigits(2);
		df.setMinimumFractionDigits(2);

	} // dynParameter

	ArrayList paymentdata = new ArrayList();

	private void loadBankAccount() {
		paymentdata.clear();
		m_selectionList.clear();

		if (collecField.getValue() != null && !collecField.getValue().isEmpty()) {
			String sql = "select T_PrimaryCollectionBPLine_ID from T_PrimaryCollectionBPLine" + " where  value='"
					+ collecField.getValue() + "' ";
			T_PrimaryCollectionBPLine_ID = DB.getSQLValue(null, sql);
		} else {
			T_PrimaryCollectionBPLine_ID = 0;
		}

		paymentdata = getBankAccountData(bankAccountField.getValue(), bPartnerLookup.getValue(),
				documentNoField.getValue().toString(), dateFromField.getValue(), dateToField.getValue(),
				amtFromField.getValue(), amtToField.getValue(), documentTypeField.getValue(),
				tenderTypeField.getValue(), authorizationField.getValue().toString(), reconDateField.getValue(),
				T_PrimaryCollectionBPLine_ID,m_AD_Org_ID);

		addInvoice();
		totalAmt = Env.ZERO;
		for (int i = 0; i < paymentdata.size(); i++) {
			Vector line = (Vector) paymentdata.get(i);
			addInvoiceLine(line);

			// ==charge field
			/*
			 * Listbox chargeField = new Listbox(); chargeField.setRows(1);
			 * chargeField.setMold("select"); KeyNamePair[] chargeFieldKeyNamePair =
			 * getCharge();
			 * 
			 * for (int j = 0; j< chargeFieldKeyNamePair.length; j++) {
			 * chargeField.appendItem(chargeFieldKeyNamePair[j].getName(),
			 * chargeFieldKeyNamePair[j]); } chargeField.addEventListener(Events.ON_SELECT,
			 * this); chargeField.setEnabled(false); chargeField.setStyle("width:200px");
			 */
			MLookup chargeL = null;
			try {
				chargeL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 3333 /* C_Charge.C_Charge_ID */,
						DisplayType.Table, Env.getLanguage(Env.getCtx()), "C_Charge_ID", 200 /* C_Charge C_Charge */,
						false, "");
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			WTableDirEditor chargeField = new WTableDirEditor("C_Charge_ID", true, false, true, chargeL);
			chargeField.addValueChangeListener(this);
			chargeField.setReadWrite(false);
			line.add(chargeField); // ==7

			WNumberEditor tAmt = new WNumberEditor("tAmt", false, false, true, DisplayType.Amount,
					Msg.translate(Env.getCtx(), "tAmt"));
			tAmt.setValue(Env.ZERO);
			line.add(tAmt); // ==8

			WNumberEditor cAmt = new WNumberEditor("cAmt", false, false, true, DisplayType.Amount,
					Msg.translate(Env.getCtx(), "cAmt"));
			cAmt.setValue(Env.ZERO);
			line.add(cAmt); // ==9

			Checkbox cb = new Checkbox();
			cb.setSelected(true);
			cb.setEnabled(true);
			cb.addActionListener(this);
			line.add(cb); // ==10

			WNumberEditor PayAmtfield = (WNumberEditor) line.get(4);
			BigDecimal PayAmt = (BigDecimal) PayAmtfield.getValue();
			line.add(PayAmt); // ==11

			//
			paymentdata.set(i, line);

			totalAmt = totalAmt.add(PayAmt);

		}

		TotalField.setValue(df.format(totalAmt));
	}

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {

		bankAccountLabel.setText(Msg.translate(Env.getCtx(), "C_BankAccount_ID"));
		authorizationLabel.setText(Msg.translate(Env.getCtx(), "R_AuthCode"));

		documentTypeLabel.setText(Msg.translate(Env.getCtx(), "C_DocType_ID"));
		tenderTypeLabel.setText(Msg.translate(Env.getCtx(), "TenderType"));

		dateFromField.getComponent().setTooltiptext(Msg.translate(Env.getCtx(), "DateFrom"));
		dateToField.getComponent().setTooltiptext(Msg.translate(Env.getCtx(), "DateTo"));

		amtFromField.getComponent().setTooltiptext(Msg.translate(Env.getCtx(), "AmtFrom"));
		amtToField.getComponent().setTooltiptext(Msg.translate(Env.getCtx(), "AmtTo"));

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
		// row1.setStyle("border-width:0.1px;background:#F0F8FF");

		row1.appendCellChild(bankAccountLabel.rightAlign(), 1);
		row1.appendCellChild(bankAccountField.getComponent(), 2);
		ZKUpdateUtil.setWidth(bankAccountField.getComponent(), "70%");
		row1.appendCellChild(documentNoLabel.rightAlign(), 1);
		row1.appendCellChild(documentNoField.getComponent(), 2);
		ZKUpdateUtil.setWidth(documentNoField.getComponent(), "70%");

		row1 = rows.newRow();
		row1.appendCellChild(documentTypeLabel.rightAlign(), 1);
		row1.appendCellChild(documentTypeField.getComponent(), 2);
		ZKUpdateUtil.setWidth(documentTypeField.getComponent(), "70%");
		row1.appendCellChild(authorizationLabel.rightAlign(), 1);
		row1.appendCellChild(authorizationField.getComponent(), 2);
		ZKUpdateUtil.setWidth(authorizationField.getComponent(), "70%");

		row1 = rows.newRow();
		row1.appendCellChild(tenderTypeLabel.rightAlign(), 1);
		row1.appendCellChild(tenderTypeField.getComponent(), 2);
		ZKUpdateUtil.setWidth(tenderTypeField.getComponent(), "70%");

		row1.appendCellChild(amtFromLabel.rightAlign(), 1);
		Hbox hbox = new Hbox();
		hbox.appendChild(amtFromField.getComponent());
		hbox.appendChild(amtToLabel.rightAlign());
		hbox.appendChild(amtToField.getComponent());
		row1.appendCellChild(hbox, 2);

		row1 = rows.newRow();
		row1.appendCellChild(BPartner_idLabel.rightAlign(), 1);
		row1.appendCellChild(bPartnerLookup.getComponent(), 2);
		ZKUpdateUtil.setWidth(bPartnerLookup.getComponent(), "70%");

		row1.appendCellChild(dateFromLabel.rightAlign(), 1);

		hbox = new Hbox();
		hbox.appendChild(dateFromField.getComponent());
		hbox.appendChild(dateToLabel.rightAlign());
		hbox.appendChild(dateToField.getComponent());
		row1.appendCellChild(hbox, 2);

		row1 = rows.newRow();
		row1.appendCellChild(reconDateLabel.rightAlign(), 1);
		row1.appendCellChild(reconDateField.getComponent(), 2);

		// row1.appendCellChild(collecLabel.rightAlign(),1);
		// row1.appendCellChild(collecField,1);
		collecField.addEventListener(Events.ON_CHANGE, this);

		ZKUpdateUtil.setWidth(collecField, "100%");

		// row1.appendCellChild(refreshButton,1);

		Div divbtn = new Div();
		row1.appendCellChild(divbtn, 2);
		divbtn.setStyle("display:flex; justify-content:center;");
		divbtn.appendChild(refreshButton);
		refreshButton.setLabel("Refresh");
		refreshButton.addEventListener(Events.ON_CLICK, this);
		refreshButton.setImage(ThemeManager.getThemeResource("images/Refresh16.png"));
		refreshButton.setStyle("font-weight: bold; color: blue;");
		confirmPanel.setEnabled("Ok", true);

	} // createSelectionPanel

	private Grid totalgrid = new Grid();
	Rows prows1 = totalgrid.newRows();
	Row topRow1 = null;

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

		Caption c1 = new Caption("Select");
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);

		grptotalPanel.getChildren().clear();
		Caption title2 = new Caption("Payment");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:50%; width:100%;left:0%;position:absolute; overflow:auto");
		this.appendChild(grptotalPanel);

		grpTotal.setStyle("height:7%;overflow:auto;position:absolute;width:99%;top:85%;");
		this.appendChild(grpTotal);

		confirmPanel.setStyle("height:30px; width:12.5%;top:94%; position:absolute; right:2%;overflow:auto");
		this.appendChild(confirmPanel);
		this.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);

	} // createMainPanel

	Checkbox allcb = new Checkbox();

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

		Caption title2 = new Caption("Payment");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:96%; width:99%;  overflow:auto");
		summaryListPanel.appendChild(grptotalPanelLayout);
		productColRow = productRows.newRow();

		Label t = new Label("Select");
		t.setStyle("font-weight:bold;color:blue");

		// productColRow.appendCellChild(t,1);//allSelectField);

		productColRow.appendCellChild(allSelectField, 1);// );
		allSelectField.addActionListener(this);

		t = new Label("Org");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 3);

		t = new Label("Date");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 2);

		t = new Label("Payment");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 3);

		t = new Label("Currency");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 1);

		t = new Label("Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 2);

		t = new Label("Converted");
		t.setStyle("font-weight:bold;color:blue");
		// productColRow.appendCellChild(t,2);

		t = new Label("Business Partner");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 2);

		t = new Label("Account Name");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 3);

		t = new Label("Transfer Account Name");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 2);

		t = new Label("Transfer User Name ");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 1);

		t = new Label("Collection No");
		t.setStyle("font-weight:bold;color:blue");
		// productColRow.appendCellChild(t,2);
	}

	private void addInvoiceLine(Vector line) {
		WDateEditor datefield = (WDateEditor) line.get(1);
		Timestamp date = (Timestamp) datefield.getValue();
		KeyNamePair pp = (KeyNamePair) line.get(2);
		KeyNamePair cc = (KeyNamePair) line.get(3);

		WNumberEditor PayAmtfield = (WNumberEditor) line.get(4);
		BigDecimal PayAmt = (BigDecimal) PayAmtfield.getValue();
		BigDecimal ConvAmt = (BigDecimal) line.get(5);
		String bp = line.get(6) + "";
		int C_Payment_ID = (Integer) pp.getKey();
		MPaymentExt pay = new MPaymentExt(Env.getCtx(), C_Payment_ID, get_TrxName());

		productColRow = productRows.newRow();

		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productColRow.appendCellChild(cb);

		// Vector line=new Vector();

		String aa = "";
		MOrg org = new MOrg(Env.getCtx(), pay.getAD_Org_ID(), null);
		aa = "" + org.getName();
		productColRow.appendCellChild(new Label(aa), 3);

		// aa=""+date;
		DateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
		String text = dateFormat.format(date);
		aa = text;
		productColRow.appendCellChild(new Label(aa), 2);

		aa = "" + pp.getName();
		productColRow.appendCellChild(new Label(aa), 3);

		aa = "" + cc.getName();
		productColRow.appendCellChild(new Label(aa), 1);

		aa = df.format(PayAmt); // ""+PayAmt.setScale(2,BigDecimal.ROUND_HALF_UP);
		Label t = new Label(aa);
		t.setStyle("font-weight: bold");
		productColRow.appendCellChild(t.rightAlign(), 2);

		aa = "" + ConvAmt.setScale(2, BigDecimal.ROUND_HALF_UP);
		// productColRow.appendCellChild(new Label(aa),2);

		if (bp != null && !bp.equals("null") && !bp.isEmpty())
			aa = "" + bp;
		else
			aa = "";
		productColRow.appendCellChild(new Label(aa), 2);

		//productColRow.appendCellChild(new Label(pay.getC_BankAccount().getName()), 3);
		if (pay.getC_BankAccount_ID() > 0) {
			MBankAccount acct = new MBankAccount(Env.getCtx(),pay.getC_BankAccount_ID(), null);
			aa = "" + acct.getBank().getName()+" ("+ acct.get_ValueAsString("Name")+")";
		}
		else
			aa = "";
		productColRow.appendCellChild(new Label(aa), 3);

		if (pay.getRef_C_Payment_ID() > 0) {
			MPayment refpay = new MPayment(Env.getCtx(), pay.getRef_C_Payment_ID(), get_TrxName());
			productColRow.appendCellChild(new Label(refpay.getC_BankAccount().getName()), 2);
		} else {
			productColRow.appendCellChild(new Label(""), 2);

		}

		MUser usr = new MUser(Env.getCtx(), pay.getCreatedBy(), null);
		productColRow.appendCellChild(new Label(usr.getName()), 1);

		/*
		 * if(pay.getT_PrimaryCollectionBPLine_ID() > 0) {
		 * aa=""+pay.getT_PrimaryCollectionBPLine().getValue(); t=new Label(aa);
		 * t.setStyle("font-weight: bold"); productColRow.appendCellChild(t,2); }else {
		 * productColRow.appendCellChild(new Label(),2); }
		 */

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

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			// need to de-select the others in group

			//////////////////////////////// my enable okk
			enableOK();

		} // JCheckBox or JRadioButton
		else if (source == refreshButton) {

			loadBankAccount();

		} else if (source == collecField) {

			loadBankAccount();
		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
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

		dataList.clear();
		Timestamp datetrx = null;
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				Vector line = (Vector) paymentdata.get(i);

				WDateEditor datefield = (WDateEditor) line.get(1);
				Timestamp date = (Timestamp) datefield.getValue();

				if (m_datetrx != null && !m_datetrx.equals(date)) {
					/*
					 * FDialog.error(m_WindowNo, this, "Error",
					 * "Please Select Payment of Same Date."
					 * +". Record of date: "+m_datetrx.toString().substring(0,10) +
					 * "  already exist for Processing "); return;
					 */
				}

				if (datetrx == null) {
					datetrx = date;
				} else {
					if (!datetrx.equals(date)) {
						// FDialog.error(m_WindowNo, this, "Error", "Please Select Payment of Same
						// Date.");
						// return;
					}
				}
				dataList.add(line);
				// KeyNamePair pp = (KeyNamePair)line.get(2);
				// m_selectedIDList=m_selectedIDList+pp.getKey()+",";
			}
		}
		dispose();
	}

	int paymentId = 0;
	int print_ID = 0;

	private void payment_Save() {

	}

	private void clearAll() {

	}

	private void cmd_selection(Object source) {

		if (source == allSelectField) {

			for (int i = 0; i < m_selectionList.size(); i++) {
				Checkbox cb = (Checkbox) m_selectionList.get(i);
				cb.setSelected(isSelectionSelected(source));
			}
		} else {

			int loc = m_selectionList.indexOf(source);

			Timestamp datetrx = null;
			for (int i = 0; i < m_selectionList.size(); i++) {
				Checkbox cb = (Checkbox) m_selectionList.get(i);

				Vector line = (Vector) paymentdata.get(i);
				WDateEditor datefield = (WDateEditor) line.get(1);
				Timestamp date = (Timestamp) datefield.getValue();

				if (cb.isSelected()) {

					if (m_datetrx != null && !m_datetrx.equals(date)) {
						/*
						 * cb.setSelected(false); FDialog.error(m_WindowNo, this, "Error",
						 * "Please Select Payment of Same Date."
						 * +". Record of date: "+m_datetrx.toString().substring(0,10) +
						 * "  already exist for Processing "); return;
						 */
					}

					if (datetrx == null) {
						datetrx = date;
					} else {
						if (!datetrx.equals(date)) {
							// cb.setSelected(false);
							// FDialog.error(m_WindowNo, this, "Error", "Please Select Payment of Same
							// Date.");
							// return;
						}

						if (m_datetrx != null && !m_datetrx.equals(date)) {
							/*
							 * cb.setSelected(false); FDialog.error(m_WindowNo, this, "Error",
							 * "Please Select Payment of Same Date."
							 * +". Record of date: "+m_datetrx.toString().substring(0,10) +
							 * "  already exist for Processing"); return;
							 */
						}
					}
				}

				/*
				 * if(i != loc && cb.isSelected() ) { cb.setSelected(false); }
				 */
			}
		}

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

		} else if (name.equals("C_BPartner_ID")) {
			if (value != null) {

			}
		} else if (name.equals("C_Invoice_ID")) {

		} else if (name.equals("invPayAmtField")) {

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
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_BankStatement)) {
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

	protected ArrayList getBankAccountData(Object BankAccount, Object BPartner, String DocumentNo, Object DateFrom,
			Object DateTo, Object AmtFrom, Object AmtTo, Object DocType, Object TenderType, String AuthCode,
			Object ReconDate, int collectionnoID, int  AD_Org_ID) {
		ArrayList data = new ArrayList();

		StringBuilder sql = new StringBuilder();
		sql.append("SELECT p.DateTrx,p.C_Payment_ID,p.DocumentNo, p.C_Currency_ID,c.ISO_Code, p.PayAmt,");
		sql.append("currencyConvertPayment(p.C_Payment_ID,ba.C_Currency_ID), bp.Name ");
		sql.append("FROM C_BankAccount ba");
		sql.append(" INNER JOIN C_Payment_v p ON (p.C_BankAccount_ID=ba.C_BankAccount_ID)");
		sql.append(" INNER JOIN C_Currency c ON (p.C_Currency_ID=c.C_Currency_ID)");
		sql.append(" LEFT OUTER JOIN C_BPartner bp ON (p.C_BPartner_ID=bp.C_BPartner_ID) ");
		sql.append(getSQLWhere(BPartner, DocumentNo, DateFrom, DateTo, AmtFrom, AmtTo, DocType, TenderType, AuthCode,
				ReconDate, collectionnoID, BankAccount,AD_Org_ID));
		sql.append(" ORDER BY p.DateTrx");

		int cnt = 0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			setParameters(pstmt, BankAccount, BPartner, DocumentNo, DateFrom, DateTo, AmtFrom, AmtTo, DocType,
					TenderType, AuthCode, ReconDate, collectionnoID,AD_Org_ID);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>(6);
				line.add(Boolean.FALSE); // 0-Selection
				// line.add(rs.getTimestamp(1)); // 1-DateTrx
				WDateEditor datepayField = new WDateEditor("Datepay", false, false, true,
						Msg.translate(Env.getCtx(), "Datepay"));
				datepayField.setValue(rs.getTimestamp(1));
				line.add(datepayField); // 1-DateTrx
				KeyNamePair pp = new KeyNamePair(rs.getInt(2), rs.getString(3));
				line.add(pp); // 2-C_Payment_ID
				pp = new KeyNamePair(rs.getInt(4), rs.getString(5));
				line.add(pp); // 3-Currency
				// line.add(rs.getBigDecimal(6)); // 4-PayAmt
				WNumberEditor payAmt = new WNumberEditor("payAmt", false, false, true, DisplayType.Amount,
						Msg.translate(Env.getCtx(), "payAmt"));
				payAmt.addValueChangeListener(this);
				payAmt.setValue(rs.getBigDecimal(6));
				line.add(payAmt); // 4-PayAmt
				line.add(rs.getBigDecimal(7)); // 5-Conv Amt
				line.add(rs.getString(8)); // 6-BParner

				data.add(line);
				cnt++;
				if (cnt >= 300) {
					break;
				}
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return data;
	}

	public String getSQLWhere(Object BPartner, String DocumentNo, Object DateFrom, Object DateTo, Object AmtFrom,
			Object AmtTo, Object DocType, Object TenderType, String AuthCode, Object ReconDate, int collectionnoID,
			Object bankAccount, int AD_Org_ID) {
		StringBuilder sql = new StringBuilder();
		sql.append("WHERE p.Processed='Y' AND p.IsReconciled='N'" + " and p.AD_Client_ID = "
				+ Env.getAD_Client_ID(Env.getCtx()));
		//sql.append(" AND p.DocStatus IN ('CO','CL','RE','VO') AND p.PayAmt<>0");
		sql.append(" AND p.DocStatus IN ('CO','CL') AND p.PayAmt<>0");
		// sql.append(" AND ( p.C_BankAccount_ID = ? or ? is null) ");
		sql.append(
				" AND NOT EXISTS (SELECT * FROM C_BankStatementLine l WHERE p.C_Payment_ID=l.C_Payment_ID AND l.StmtAmt <> 0)");
		if (m_selectedIDList.length() > 1) {
			m_selectedIDList = m_selectedIDList.substring(0, m_selectedIDList.length() - 1);
			sql.append(" AND p.C_Payment_ID not in(" + m_selectedIDList + ") ");
		}

		if (DocType != null)
			sql.append(" AND p.C_DocType_ID=?");
		if (TenderType != null && TenderType.toString().length() > 0)
			sql.append(" AND p.TenderType=?");
		if (BPartner != null)
			sql.append(" AND p.C_BPartner_ID=?");

		if (DocumentNo.length() > 0)
			sql.append(" AND UPPER(p.DocumentNo) LIKE ?");
		if (AuthCode.length() > 0)
			sql.append(" AND p.R_AuthCode LIKE ?");

		if (AmtFrom != null || AmtTo != null) {
			BigDecimal from = (BigDecimal) AmtFrom;
			BigDecimal to = (BigDecimal) AmtTo;
			if (from == null && to != null)
				sql.append(" AND p.PayAmt <= ?");
			else if (from != null && to == null)
				sql.append(" AND p.PayAmt >= ?");
			else if (from != null && to != null)
				sql.append(" AND p.PayAmt BETWEEN ? AND ?");
		}

		if (DateFrom != null || DateTo != null) {
			Timestamp from = (Timestamp) DateFrom;
			Timestamp to = (Timestamp) DateTo;
			if (from == null && to != null)
				sql.append(" AND TRUNC(p.DateTrx) <= ?");
			else if (from != null && to == null)
				sql.append(" AND TRUNC(p.DateTrx) >= ?");
			else if (from != null && to != null)
				sql.append(" AND TRUNC(p.DateTrx) BETWEEN ? AND ?");
		}

		if (ReconDate != null) {
			Timestamp reconDate = (Timestamp) ReconDate;
			if (reconDate != null)
				sql.append(" AND TRUNC(p.DateTrx) = ?");
		}

		if (collectionnoID > 0) {
			sql.append(
					" AND  p.C_Payment_ID in (select C_Payment_ID  from  C_Payment where T_PrimaryCollectionBPLine_ID = ? )");
		}

		if (m_fileterdate != null) {
			sql.append(" AND TRUNC(p.DateTrx) <= ?");
		}

		if (bankAccount != null) {
			sql.append(" AND  p.C_BankAccount_ID = ? ");
		}
		
		if(AD_Org_ID > 0) {
			sql.append(" AND  p.AD_Org_ID = ? ");
		}

		if (log.isLoggable(Level.FINE))
			log.fine(sql.toString());
		return sql.toString();
	}

	void setParameters(PreparedStatement pstmt, Object BankAccount, Object BPartner, String DocumentNo, Object DateFrom,
			Object DateTo, Object AmtFrom, Object AmtTo, Object DocType, Object TenderType, String AuthCode,
			Object ReconDate, int collectionnoID, int AD_Org_ID) throws SQLException {
		// Get StatementDate
		// Timestamp ts = (Timestamp) getGridTab().getValue("StatementDate");
		// if (ts == null)
		// ts = new Timestamp(System.currentTimeMillis());

		int index = 1;

		// pstmt.setTimestamp(index++, ts);
		// pstmt.setInt(index++, BankAccount != null ? (Integer) BankAccount : (Integer)
		// m_C_BankAccount_ID);

		if (DocType != null)
			pstmt.setInt(index++, (Integer) DocType);

		if (TenderType != null && TenderType.toString().length() > 0)
			pstmt.setString(index++, (String) TenderType);

		if (BPartner != null)
			pstmt.setInt(index++, (Integer) BPartner);

		if (DocumentNo.length() > 0)
			pstmt.setString(index++, getSQLText(DocumentNo));

		if (AuthCode.length() > 0)
			pstmt.setString(index++, getSQLText(AuthCode));

		if (AmtFrom != null || AmtTo != null) {
			BigDecimal from = (BigDecimal) AmtFrom;
			BigDecimal to = (BigDecimal) AmtTo;
			if (log.isLoggable(Level.FINE))
				log.fine("Amt From=" + from + ", To=" + to);
			if (from == null && to != null)
				pstmt.setBigDecimal(index++, to);
			else if (from != null && to == null)
				pstmt.setBigDecimal(index++, from);
			else if (from != null && to != null) {
				pstmt.setBigDecimal(index++, from);
				pstmt.setBigDecimal(index++, to);
			}
		}

		if (DateFrom != null || DateTo != null) {
			Timestamp from = (Timestamp) DateFrom;
			Timestamp to = (Timestamp) DateTo;
			if (log.isLoggable(Level.FINE))
				log.fine("Date From=" + from + ", To=" + to);
			if (from == null && to != null)
				pstmt.setTimestamp(index++, to);
			else if (from != null && to == null)
				pstmt.setTimestamp(index++, from);
			else if (from != null && to != null) {
				pstmt.setTimestamp(index++, from);
				pstmt.setTimestamp(index++, to);
			}
		}

		if (ReconDate != null) {
			Timestamp reconDate = (Timestamp) ReconDate;
			if (reconDate != null)
				pstmt.setTimestamp(index++, reconDate);
		}

		if (collectionnoID > 0) {
			pstmt.setInt(index++, collectionnoID);
		}

		if (m_fileterdate != null) {
			pstmt.setTimestamp(index++, m_fileterdate);
		}

		if (BankAccount != null) {
			pstmt.setInt(index++, (Integer) BankAccount);
		}
		
		if(AD_Org_ID > 0) {
			pstmt.setInt(index++, AD_Org_ID);
		}
	}

	private String getSQLText(String text) {
		String s = text.toUpperCase();
		if (!s.endsWith("%"))
			s += "%";
		if (log.isLoggable(Level.FINE))
			log.fine("String=" + s);
		return s;
	}

	private KeyNamePair[] getCharge() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select c.C_Charge_ID,c.name " + " from C_Charge c "
		// + " JOIN C_ChargeType ct ON (ct.C_ChargeType_ID = c.C_ChargeType_ID) "
				+ " where "// lower(ct.name) like '%advance%' "
				// + " and "
				+ "c.ad_client_id=" + AD_Client_ID + " order by c.name ";

		return DB.getKeyNamePairs(sql, true);
	}

	private void addtotalpanel() {
		// grpTotal.setVisible(false);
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
		Label t = new Label();
		TotalLabel.setStyle("font-weight: bold");
		TotalRow.appendCellChild(TotalLabel.rightAlign(), 10);
		TotalRow.appendCellChild(TotalField.rightAlign(), 2);
		TotalRow.appendCellChild(t.rightAlign(), 8);
		TotalField.setStyle("font-weight: bold");

	}

}
