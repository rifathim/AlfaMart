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
package org.sysnova.webui.apps.form;

import static org.compiere.model.SystemIDs.COLUMN_C_INVOICE_C_BPARTNER_ID;
import static org.compiere.model.SystemIDs.COLUMN_C_INVOICE_C_CURRENCY_ID;
import static org.compiere.model.SystemIDs.COLUMN_C_PERIOD_AD_ORG_ID;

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
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Vector;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.adempiere.util.Callback;
import org.adempiere.webui.ClientInfo;
import org.adempiere.webui.LayoutUtils;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.Column;
import org.adempiere.webui.component.Columns;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Datebox;
import org.adempiere.webui.component.DocumentLink;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.GridFactory;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.ListModelTable;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.ListboxFactory;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.WListbox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.event.WTableModelEvent;
import org.adempiere.webui.event.WTableModelListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.panel.StatusBarPanel;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.apps.form.Allocation;
import org.compiere.minigrid.IMiniTable;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MBPartner;
import org.compiere.model.MBPartnerLocation;
import org.compiere.model.MDiscountSchemaBreak;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MPayment;
import org.compiere.model.MPeriod;
import org.compiere.model.MPriceList;
import org.compiere.model.MRole;
import org.compiere.model.MUser;
import org.compiere.model.M_Registration;
import org.compiere.process.DocAction;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.util.TrxRunnable;
import org.compiere.util.Util;
import org.sysnova.model.MPaymentExt;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Borderlayout;
import org.zkoss.zul.Center;
import org.zkoss.zul.Div;
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Hlayout;
import org.zkoss.zul.North;
import org.zkoss.zul.South;

import static org.adempiere.webui.ClientInfo.*;

/**
 * Allocation Form
 *
 * @author Jorg Janke
 * @version $Id: VAllocation.java,v 1.2 2006/07/30 00:51:28 jjanke Exp $
 * 
 *          Contributor : Fabian Aguilar - OFBConsulting - Multiallocation
 */
public class WConfirmCustomerPayment
		implements IFormController, EventListener<Event>, WTableModelListener, ValueChangeListener {

	private CustomForm form = new CustomForm();
	private static CLogger log = CLogger.getCLogger(WConfirmCustomerPayment.class);

	/**
	 * Initialize Panel
	 * 
	 * @param WindowNo window
	 * @param frame    frame
	 */
	public WConfirmCustomerPayment() {
		Env.setContext(Env.getCtx(), form.getWindowNo(), "IsSOTrx", "Y"); // defaults to no
		try {
			// super.dynInit();
			dynInit();
			zkInit();
			calculate();
			loadBPartner();
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}

		if (ClientInfo.isMobile()) {
			ClientInfo.onClientInfo(form, this::onClientInfo);
		}
	} // init

	//
	private Borderlayout mainLayout = new Borderlayout();
	private Panel parameterPanel = new Panel();
	private Panel allocationPanel = new Panel(); // footer
	private Grid parameterLayout = GridFactory.newGridLayout();
	private Label bpartnerLabel = new Label();
	private WTableDirEditor bpartnerSearch = null;
	private WListbox invoiceTable = ListboxFactory.newDataTable();
	private WListbox paymentTable = ListboxFactory.newDataTable();
	private Borderlayout infoPanel = new Borderlayout();
	private Panel paymentPanel = new Panel();
	private Panel invoicePanel = new Panel();
	private Label paymentLabel = new Label();
	private Label invoiceLabel = new Label();
	private Borderlayout paymentLayout = new Borderlayout();
	private Borderlayout invoiceLayout = new Borderlayout();
	private Label paymentInfo = new Label();
	private Label invoiceInfo = new Label();
	private Grid allocationLayout = GridFactory.newGridLayout();
	private Label differenceLabel = new Label();
	private Textbox differenceField = new Textbox();
	private Button allocateButton = new Button();
	private Button refreshButton = new Button();
	private Label currencyLabel = new Label();
	private WTableDirEditor currencyPick = null;
	private Checkbox multiCurrency = new Checkbox();
	private Label chargeLabel = new Label();
	private WTableDirEditor chargePick = null;
	private Label DocTypeLabel = new Label();
	private WTableDirEditor DocTypePick = null;
	private Label allocCurrencyLabel = new Label();
	private Hlayout statusBar = new Hlayout();
	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();
	private Checkbox autoWriteOff = new Checkbox();
	private Label organizationLabel = new Label();
	private WTableDirEditor organizationPick;
	private int noOfColumn;

	// ====================by ayesha
	private Label createdQLabel = new Label("Date Range");
	private Datebox createdQFrom = new Datebox();
	private Datebox createdQTo = new Datebox();

	private int loginUser_ID = 0;
	private int AD_Client_ID = 0;
	private int AD_Org_ID = 0;

	int C_BP_Group_ID = 0;
	private Label bpgLabel = new Label("BP Group");
	private Listbox bpgField = new Listbox();

	private Panel southPanel = new Panel();
	private ConfirmPanel confirmPanel = new ConfirmPanel(true, true, false, false, false, true, false);

	private ArrayList m_printbtnList = new ArrayList();
	private ArrayList m_voidbtnList = new ArrayList();
	ArrayList reversebtnList = new ArrayList();
	private ArrayList m_paymentIDList = new ArrayList();
	HashMap hm = new HashMap();
	int m_AD_Org_ID = 0;
	int m_C_BPartner_ID = 0;

	Trx trx = null;
	int ARcr_c_doctype_id = 0;
	int charge_ID = 0;
	// end

	/**
	 * Static Init
	 * 
	 * @throws Exception
	 */
	private void zkInit() throws Exception {
		//
		Div div = new Div();
		div.setStyle("height: 100%; width: 100%; overflow: auto;");

		div.appendChild(mainLayout);
		form.appendChild(div);
		ZKUpdateUtil.setWidth(mainLayout, "100%");

		/////
		mainLayout.setStyle("min-height: 600px");
		/////

		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		autoWriteOff.setSelected(false);
		autoWriteOff.setText(Msg.getMsg(Env.getCtx(), "AutoWriteOff", true));
		autoWriteOff.setTooltiptext(Msg.getMsg(Env.getCtx(), "AutoWriteOff", false));
		//
		parameterPanel.appendChild(parameterLayout);
		allocationPanel.appendChild(allocationLayout);
		bpartnerLabel.setText(Msg.translate(Env.getCtx(), "C_BPartner_ID"));
		paymentLabel.setText(" " + Msg.translate(Env.getCtx(), "C_Payment_ID"));
		invoiceLabel.setText(" " + Msg.translate(Env.getCtx(), "C_Invoice_ID"));
		paymentPanel.appendChild(paymentLayout);
		invoicePanel.appendChild(invoiceLayout);
		invoiceInfo.setText(".");
		paymentInfo.setText(".");
		chargeLabel.setText(" " + Msg.translate(Env.getCtx(), "C_Charge_ID"));
		DocTypeLabel.setText(" " + Msg.translate(Env.getCtx(), "C_DocType_ID"));
		differenceLabel.setText(Msg.getMsg(Env.getCtx(), "Difference"));
		differenceField.setText("0");
		differenceField.setReadonly(true);
		differenceField.setStyle("text-align: right");
		allocateButton.setLabel(Util.cleanAmp(Msg.getMsg(Env.getCtx(), "Process")));
		allocateButton.addActionListener(this);
		refreshButton.setLabel(Util.cleanAmp(Msg.getMsg(Env.getCtx(), "Refresh")));
		refreshButton.addActionListener(this);
		refreshButton.setAutodisable("self");
		currencyLabel.setText(Msg.translate(Env.getCtx(), "C_Currency_ID"));
		multiCurrency.setText(Msg.getMsg(Env.getCtx(), "MultiCurrency"));
		multiCurrency.addActionListener(this);
		allocCurrencyLabel.setText(".");

		organizationLabel.setText(Msg.translate(Env.getCtx(), "AD_Org_ID"));

		// parameters layout
		North north = new North();
		north.setBorder("none");
		north.setSplittable(true);
		north.setCollapsible(true);
		mainLayout.appendChild(north);
		north.appendChild(parameterPanel);

		layoutParameterAndSummary();

		// payment layout
		paymentPanel.appendChild(paymentLayout);
		ZKUpdateUtil.setWidth(paymentPanel, "100%");
		ZKUpdateUtil.setWidth(paymentLayout, "100%");
		ZKUpdateUtil.setVflex(paymentPanel, "1");
		ZKUpdateUtil.setVflex(paymentLayout, "1");

		// payment layout north - label
		north = new North();
		north.setBorder("none");
		paymentLayout.appendChild(north);
		north.appendChild(paymentLabel);
		ZKUpdateUtil.setVflex(paymentLabel, "min");

		// payment layout center - payment list
		Center center = new Center();
		paymentLayout.appendChild(center);
		center.appendChild(paymentTable);
		ZKUpdateUtil.setWidth(paymentTable, "100%");
		ZKUpdateUtil.setVflex(paymentTable, "1");
		center.setBorder("none");

		// mainlayout center - payment + invoice
		center = new Center();
		mainLayout.appendChild(center);
		center.appendChild(infoPanel);
		ZKUpdateUtil.setHflex(infoPanel, "1");
		ZKUpdateUtil.setVflex(infoPanel, "1");

		infoPanel.setStyle("border: none");
		ZKUpdateUtil.setWidth(infoPanel, "100%");

		// north of mainlayout center - payment
		north = new North();
		north.setBorder("none");
		infoPanel.appendChild(north);
		north.appendChild(paymentPanel);
		north.setAutoscroll(true);
		north.setSplittable(true);
		north.setSize("80%");
		north.setCollapsible(true);

	} // jbInit

	protected void layoutParameterAndSummary() {
		Rows rows = null;
		Row row = null;

		setupParameterColumns();

		rows = parameterLayout.newRows();
		row = rows.newRow();

		organizationLabel.setStyle("font-weight: bold");
		row.appendCellChild(organizationLabel, 1);
		ZKUpdateUtil.setHflex(organizationPick.getComponent(), "true");
		row.appendCellChild(organizationPick.getComponent(), 2);
		organizationPick.showMenu();

		bpgLabel.setStyle("font-weight: bold");
		row.appendCellChild(bpgLabel, 1);
		bpgField.setRows(1);
		bpgField.setMold("select");
		KeyNamePair[] bpgFieldKeyNamePair = getBPGroup();

		for (int i = 0; i < bpgFieldKeyNamePair.length; i++) {
			bpgField.appendItem(bpgFieldKeyNamePair[i].getName(), bpgFieldKeyNamePair[i]);
		}
		row.appendCellChild(bpgField, 2);
		bpgField.setStyle("width:180px");
		bpgField.addActionListener(this);

		bpartnerLabel.setStyle("font-weight: bold");
		row.appendCellChild(bpartnerLabel, 1);
		ZKUpdateUtil.setHflex(bpartnerSearch.getComponent(), "true");
		row.appendCellChild(bpartnerSearch.getComponent(), 2);
		bpartnerSearch.showMenu();

		// row.appendChild(dateLabel.rightAlign());
		// row.appendChild(dateField.getComponent());
		createdQLabel.setStyle("font-weight: bold");
		row.appendCellChild(createdQLabel, 1);
		Hbox hbox = new Hbox();
		hbox.appendChild(createdQFrom);
		hbox.appendChild(createdQTo);
		row.appendCellChild(hbox, 2);
		createdQFrom.addEventListener(Events.ON_CHANGE, this);
		createdQTo.addEventListener(Events.ON_CHANGE, this);

		if (noOfColumn < 6)
			LayoutUtils.compactTo(parameterLayout, noOfColumn);
		else
			LayoutUtils.expandTo(parameterLayout, noOfColumn, true);

		// =============confirm
		southPanel.appendChild(confirmPanel);
		// southPanel.appendChild(statusBar);
		South south = new South();
		south.setStyle("border: none");
		mainLayout.appendChild(south);
		south.appendChild(southPanel);
		ZKUpdateUtil.setHeight(southPanel, "100px");
		ZKUpdateUtil.setHeight(south, "64px");
		ZKUpdateUtil.setHeight(confirmPanel, "32px");
		ZKUpdateUtil.setHeight(statusBar, "32px");

		ZKUpdateUtil.setWidth(southPanel, "100%");
		ZKUpdateUtil.setWidth(confirmPanel, "100%");
		ZKUpdateUtil.setWidth(statusBar, "100%");

		LayoutUtils.addSclass("status-border", statusBar);
	}

	protected void setupParameterColumns() {
		noOfColumn = 6;
		if (maxWidth(MEDIUM_WIDTH - 1)) {
			if (maxWidth(SMALL_WIDTH - 1))
				noOfColumn = 2;
			else
				noOfColumn = 4;
		}
		if (noOfColumn == 2) {
			Columns columns = new Columns();
			Column column = new Column();
			column.setWidth("35%");
			columns.appendChild(column);
			column = new Column();
			column.setWidth("65%");
			columns.appendChild(column);
			parameterLayout.appendChild(columns);
		}
	}

	/**
	 * Dynamic Init (prepare dynamic fields)
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */
	public void dynInit() throws Exception {

		loginUser_ID = Env.getAD_User_ID(Env.getCtx());
		AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		m_AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());

		// Organization filter selection
		int AD_Column_ID = COLUMN_C_PERIOD_AD_ORG_ID; // C_Period.AD_Org_ID (needed to allow org 0)
		MLookup lookupOrg = MLookupFactory.get(Env.getCtx(), form.getWindowNo(), 0, AD_Column_ID, DisplayType.TableDir);
		organizationPick = new WTableDirEditor("AD_Org_ID", true, false, true, lookupOrg);
		organizationPick.setValue(Env.getAD_Org_ID(Env.getCtx()));
		organizationPick.addValueChangeListener(this);

		MLookup partnerL = MLookupFactory.get(Env.getCtx(), form.getWindowNo(), 2893 /* C_bpartner.C_bpartner_ID */ ,
				DisplayType.Table, Env.getLanguage(Env.getCtx()), "C_BPartner_ID", 192 /* C_BPartner Customers */ ,
				false, "");
		bpartnerSearch = new WTableDirEditor("C_BPartner_ID", true, false, true, partnerL);
		bpartnerSearch.addValueChangeListener(this);

		confirmPanel.addActionListener(this);
		// getAPDocType();
		getARDocType();

		ARcr_c_doctype_id = getDocType_ID("AR Credit Memo");
		charge_ID = getchargeID();

	} // dynInit

	protected void onClientInfo() {
		if (ClientInfo.isMobile() && form.getPage() != null) {
			if (noOfColumn > 0 && parameterLayout.getRows() != null) {
				int t = 6;
				if (maxWidth(MEDIUM_WIDTH - 1)) {
					if (maxWidth(SMALL_WIDTH - 1))
						t = 2;
					else
						t = 4;
				}
				if (t != noOfColumn) {
					parameterLayout.getRows().detach();
					if (parameterLayout.getColumns() != null)
						parameterLayout.getColumns().detach();
					if (mainLayout.getSouth() != null)
						mainLayout.getSouth().detach();
					if (allocationLayout.getRows() != null)
						allocationLayout.getRows().detach();
					layoutParameterAndSummary();
					form.invalidate();
				}
			}
		}
	}

	/**************************************************************************
	 * Action Listener. - MultiCurrency - Allocate
	 * 
	 * @param e event
	 */
	public void onEvent(Event e) {
		if (e.getTarget().getId().equals(ConfirmPanel.A_OK)) {

			payment_isCheck();
		} else if (e.getTarget().getId().equals(ConfirmPanel.A_CANCEL)) {
			SessionManager.getAppDesktop().closeActiveWindow();

		} else if (e.getTarget() == bpgField) {

			ListItem listItembankAcc = bpgField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			C_BP_Group_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				C_BP_Group_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}
			loadBPartner();
		} else {
			loadBPartner();
		}

	} // actionPerformed

	/**
	 * Table Model Listener. - Recalculate Totals
	 * 
	 * @param e event
	 */
	public void tableChanged(WTableModelEvent e) {

	} // tableChanged

	/**
	 * Vetoable Change Listener. - Business Partner - Currency - Date
	 * 
	 * @param e event
	 */
	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		if (value == null && (!name.equals("C_Charge_ID") || !name.equals("C_DocType_ID")))
			return;

		// Organization
		if (name.equals("AD_Org_ID")) {
			m_AD_Org_ID = ((Integer) value).intValue();

			loadBPartner();
		}
		// Charge
		else if (name.equals("C_Charge_ID")) {

		} else if (name.equals("C_DocType_ID")) {

		}

		// BPartner
		if (name.equals("C_BPartner_ID")) {
			bpartnerSearch.setValue(value);
			m_C_BPartner_ID = ((Integer) value).intValue();
			loadBPartner();
		}
		// Currency
		else if (name.equals("C_Currency_ID")) {

		}
		// Date for Multi-Currency
		else if (name.equals("Date") && multiCurrency.isSelected())
			loadBPartner();
	} // vetoableChange

	private void setAllocateButton() {

	}

	/**
	 * Load Business Partner Info - Payments - Invoices
	 */
	private void loadBPartner() {
		// checkBPartner();
		System.out.println(" org : " + m_AD_Org_ID);

		Vector<Vector<Object>> data = getPaymentData(multiCurrency.isSelected(), dateField.getValue(), paymentTable);
		Vector<String> columnNames = getPaymentColumnNames(multiCurrency.isSelected());

		paymentTable.clear();

		// Remove previous listeners
		paymentTable.getModel().removeTableModelListener(this);

		// Set Model
		ListModelTable modelP = new ListModelTable(data);
		modelP.addTableModelListener(this);
		paymentTable.setData(modelP, columnNames);
		setPaymentColumnClass(paymentTable, multiCurrency.isSelected());

		calculate();

		statusBar.getChildren().clear();
	} // loadBPartner

	public void calculate() {

	}

	/**************************************************************************
	 * Save Data
	 */
	private MAllocationHdr saveData() {
		if (m_AD_Org_ID > 0)
			Env.setContext(Env.getCtx(), form.getWindowNo(), "AD_Org_ID", m_AD_Org_ID);
		else
			Env.setContext(Env.getCtx(), form.getWindowNo(), "AD_Org_ID", "");
		try {
			final MAllocationHdr[] allocation = new MAllocationHdr[1];
			Trx.run(new TrxRunnable() {
				public void run(String trxName) {
					statusBar.getChildren().clear();

				}
			});

			return allocation[0];
		} catch (Exception e) {
			FDialog.error(form.getWindowNo(), form, "Error", e.getLocalizedMessage());
			return null;
		}
	} // saveData

	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * 
	 * @return
	 */
	public ADForm getForm() {
		return form;
	}

	private KeyNamePair[] getBPGroup() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());

		String sql = "" + " Select C_BP_Group_ID,name from " + " C_BP_Group  " + " WHERE isActive='Y' and AD_Client_ID="
				+ AD_Client_ID + " " + " order by name";
		return DB.getKeyNamePairs(sql, true);

	}

	public Vector<Vector<Object>> getPaymentData(boolean isMultiCurrency, Object date, IMiniTable paymentTable) {
		m_paymentIDList.clear();
		m_printbtnList.clear();
		m_voidbtnList.clear();
		reversebtnList.clear();
		hm.clear();
		int sl = 1;
		String extrawheresql = "";

		Date date2 = null;
		Timestamp createdFrom = null;
		if (createdQFrom.getValue() != null) {
			date2 = createdQFrom.getValue();
			createdFrom = new Timestamp(date2.getTime());
			extrawheresql = extrawheresql + " and pay.DateTrx >=  '" + createdFrom + "' ";
		}
		Timestamp createdTo = null;
		if (createdQTo.getValue() != null) {
			date2 = createdQTo.getValue();
			createdTo = new Timestamp(date2.getTime());
			extrawheresql = extrawheresql + " and pay.DateTrx <=  '" + createdTo + "' ";
		}
		if (m_C_BPartner_ID > 0) {

			extrawheresql = extrawheresql + " and pay.C_Bpartner_ID = " + m_C_BPartner_ID + " ";
		}

		if (C_BP_Group_ID > 0) {
			extrawheresql = extrawheresql + " and bp.C_BP_Group_ID =" + C_BP_Group_ID + " ";
		}

		System.out.println(" org : " + m_AD_Org_ID);

		Vector<Vector<Object>> data = new Vector<Vector<Object>>();
		StringBuilder sql = new StringBuilder(" Select pay.C_payment_ID, " + " pay.DocumentNo,pay.DateAcct,bp.value, "
				+ " bp.name, pay.instrumentdate,pay.payAmt " + " from 	C_payment pay "
				+ " join C_Bpartner bp on(bp.C_Bpartner_ID = pay.C_Bpartner_ID) " + " where pay.AD_Org_ID = "
				+ m_AD_Org_ID + " and pay.Docstatus='IP' " + " and pay.C_DocType_ID = " + C_DocType_ID);

		if (extrawheresql != null && !extrawheresql.isBlank()) {

			sql.append(extrawheresql);
		}
		sql.append(" ORDER BY pay.DateTrx,pay.DocumentNo");

		// role security
		// sql = new StringBuilder( MRole.getDefault(Env.getCtx(), false).addAccessSQL(
		// sql.toString(), "p", MRole.SQL_FULLYQUALIFIED, MRole.SQL_RO ) );

		// if (log.isLoggable(Level.FINE)) log.fine("PaySQL=" + sql.toString());
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			sl = 1;
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(Boolean.FALSE);
				// line.add(rs.getInt(1));
				// String sll= ""+sl;
				line.add(sl);
				MPaymentExt pay = new MPaymentExt(Env.getCtx(), rs.getInt(1), null);
				line.add(pay.getDocumentNo());
				DateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
				String datePay = dateFormat.format(pay.getDateTrx());
				line.add(datePay);
				line.add(pay.getC_BPartner().getValue());
				line.add(pay.getC_BPartner().getName());
				line.add(pay.getC_BankAccount().getName());
				if (pay.getInstrumentDate() != null) {
					datePay = dateFormat.format(pay.getInstrumentDate());
					line.add(datePay);
				} else {
					line.add("");
				}
				MUser createdby = new MUser(Env.getCtx(), pay.getCreatedBy(), null);
				line.add(createdby.getName());
				line.add(getStringtender(pay.getTenderType()));
				line.add(pay.getCheckNo());
				line.add(pay.getReferenceNo());
				DecimalFormat df = new DecimalFormat("##,##,###.##");
				df.setMinimumFractionDigits(2);
				line.add(df.format(pay.getPayAmt()));
				line.add(pay.getDescription());
				Button addBtn1 = new Button("Print");
				String tooltiptext = "Print Report .";
				addBtn1.setTooltiptext(tooltiptext);
				addBtn1.addEventListener(Events.ON_CLICK, this);
				// line.add(addBtn1);
				m_printbtnList.add(addBtn1);
				Button voidBtn = new Button("Void");
				String tooltiptext1 = "Void Payment .";
				voidBtn.setTooltiptext(tooltiptext1);
				voidBtn.addEventListener(Events.ON_CLICK, this);
				// voidBtn.setStyle("height: 20px; width:60px; left:01px; color:
				// red;font-weight:bold");
				voidBtn.setEnabled(false);
				line.add(voidBtn);
				m_voidbtnList.add(voidBtn);

				Listbox revereseListField = new Listbox();
				revereseListField.setWidth("80px");
				revereseListField.setRows(1);
				revereseListField.setMold("select");
				KeyNamePair[] shiftPair2 = null;
				ArrayList<KeyNamePair> list2 = new ArrayList<KeyNamePair>();
				list2.add(new KeyNamePair(-1, "-Select-"));
				list2.add(new KeyNamePair(1, "Reverse Correct")); // Own Vehicle"));
				list2.add(new KeyNamePair(2, "Reverse Accrual"));
				KeyNamePair[] retValue2 = new KeyNamePair[list2.size()];
				list2.toArray(retValue2);
				shiftPair2 = retValue2;

				for (int i = 0; i < shiftPair2.length; i++) {
					revereseListField.appendItem(shiftPair2[i].getName(), shiftPair2[i]);
				}
				revereseListField.addActionListener(this);
				revereseListField.setEnabled(false);
				reversebtnList.add(revereseListField);
				line.add(revereseListField);
				data.add(line);

				Vector line2 = new Vector();
				line2.add(pay.getC_BPartner_ID());
				line2.add(pay.getDateTrx());
				line2.add(pay.getC_BankAccount_ID());
				line2.add(pay.getDescription());
				line2.add(pay.getPayAmt());
				line2.add(pay.getTenderType());
				line2.add(pay.getReferenceNo());
				line2.add(pay.getC_Bank_ID());
				line2.add(pay.getBranch());
				line2.add(pay.getInstrumentDate());

				hm.put(rs.getInt(1), line2);
				m_paymentIDList.add(rs.getInt(1));
				sl = sl + 1;
				// System.out.println("sl "+sl);

			}
		} catch (SQLException e) {
			System.out.println(e.getMessage());
		} finally {
			DB.close(rs, pstmt);
		}

		return data;
	}

	public Vector<String> getPaymentColumnNames(boolean isMultiCurrency) {
		// Header Info
		Vector<String> columnNames = new Vector<String>();
		columnNames.add(Msg.getMsg(Env.getCtx(), "Select"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Sl"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Payment No"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Payment Date"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Customer Code"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Customer Name"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Bank Account"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Instrument Date"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "CreatedBy"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Instr. Type"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Cheque No"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Ref. No."));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Amount"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Remarks"));
		// columnNames.add(Msg.getMsg(Env.getCtx(), "Print MR"));
		// columnNames.add(Msg.getMsg(Env.getCtx(), "Void"));
		// columnNames.add(Msg.getMsg(Env.getCtx(), "Reverse"));
		return columnNames;
	}

	public void setPaymentColumnClass(IMiniTable paymentTable, boolean isMultiCurrency) {
		int i = 0;
		paymentTable.setColumnClass(i++, Boolean.class, false); // 0-Selection
		paymentTable.setColumnClass(i++, Integer.class, true); // 0-Selection
		paymentTable.setColumnClass(i++, String.class, true); // 1-TrxDate
		paymentTable.setColumnClass(i++, String.class, true); // 2-Value
		paymentTable.setColumnClass(i++, String.class, true); // 3-ConvAmt
		paymentTable.setColumnClass(i++, String.class, true); // 4-ConvOpen
		paymentTable.setColumnClass(i++, String.class, true); // 5-Allocated
		paymentTable.setColumnClass(i++, String.class, true); // 5-Allocated
		paymentTable.setColumnClass(i++, String.class, true); // 6-org
		paymentTable.setColumnClass(i++, String.class, true); // 6-org
		paymentTable.setColumnClass(i++, String.class, true); // 7-org
		paymentTable.setColumnClass(i++, String.class, true); // 8-org
		paymentTable.setColumnClass(i++, String.class, true); // 9-org
		paymentTable.setColumnClass(i++, String.class, true); // 10-org
		// paymentTable.setColumnClass(i++, Button.class, true); // 11-org
		// paymentTable.setColumnClass(i++, Boolean.class, false); // 12-org

		// paymentTable.setColumnClass(i++, Listbox.class, true); // 13-org

		//

		// Table UI
		// paymentTable.autoSize();
	}

	int C_DocType_ID = 0;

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

	private int getARDocType() {
		C_DocType_ID = 0;

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_DocType_ID,name from C_DocType " + " where docbasetype in ('ARR') and ad_client_id="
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

	int C_Bank_Account_ID = 0;
	BigDecimal invPayamt = Env.ZERO;
	int C_bank_ID = 0;

	private void payment_isCheck() {
		try {

			if (hm.size() <= 0) {
				FDialog.error(form.getWindowNo(), form, "Error", "No record found.");
				return;

			}
			C_Bank_Account_ID = 0;
			invPayamt = Env.ZERO;
			C_bank_ID = 0;

			boolean isselection = false;

			int pRows = paymentTable.getRowCount();
			ArrayList<Integer> paymentList = new ArrayList<Integer>(pRows);

			BigDecimal paymentAppliedAmt = Env.ZERO;
			for (int i = 0; i < pRows; i++) {
				// Payment line is selected
				if (((Boolean) paymentTable.getValueAt(i, 0)).booleanValue()) {

					System.out.println("row no: " + i);

					// Payment variables
					int C_Payment_ID = (Integer) m_paymentIDList.get(i);
					isselection = true;

					MPayment pay = new MPayment(Env.getCtx(), C_Payment_ID, null);
					if (hm.containsKey(C_Payment_ID)) {
						Vector info = (Vector) hm.get(C_Payment_ID);

						if (m_AD_Org_ID <= 0) {
							FDialog.error(form.getWindowNo(), form, "FillMandatory", "Please Enter Organization.");
							return;
						}

						int C_BPartner_ID = (Integer) info.get(0);
						Timestamp DateAcct = (Timestamp) info.get(1);
						C_Bank_Account_ID = (Integer) info.get(2);
						String desc = (String) info.get(3);
						invPayamt = (BigDecimal) info.get(4);
						String tendertype = (String) info.get(5);
						String refno = (String) info.get(6);
						C_bank_ID = (Integer) info.get(7);
						String branch = (String) info.get(8);
						Timestamp instruDate = (Timestamp) info.get(9);

						if (C_Bank_Account_ID <= 0) {
							FDialog.error(form.getWindowNo(), form, "FillMandatory",
									"Please Enter Bank Account for Payment: " + pay.getDocumentNo());
							return;
						}
						if (C_BPartner_ID <= 0) {
							FDialog.error(form.getWindowNo(), form, "FillMandatory",
									"Select business partner Payment: " + pay.getDocumentNo());
							return;

						}

						// if(T_BankBranch_ID == 0){

						if (branch != null && !branch.isEmpty() && !branch.isBlank()) {

						} else {
							// FDialog.error(form.getWindowNo(), form, "FillMandatory", "Please Enter Branch
							// Payment: "+pay.getDocumentNo());
							// return;
						}

						if (C_DocType_ID <= 0) {
							// FDialog.error(form.getWindowNo(), form, "FillMandatory", "Please Enter
							// Document Type.");
							// return;
						}

						/*
						 * if(billNoField == null || billNoField.getValue().equals("")){
						 * FDialog.error(form.getWindowNo(), form, "FillMandatory",
						 * "Please Enter Scroll No."); return; }
						 */

						if (C_bank_ID <= 0) {
							// FDialog.error(form.getWindowNo(), form, "FillMandatory", "Please Select Bank
							// Payment: "+pay.getDocumentNo());
							// return;

						}

						if (DateAcct == null) {

							FDialog.error(form.getWindowNo(), form, "FillMandatory",
									"Please Select Payment date for Payment " + pay.getDocumentNo());
							return;
						}

						String isPeriodOpen1 = isPeriodOpen(DateAcct);
						if (isPeriodOpen1 != null && !isPeriodOpen1.equals("")) {
							isPeriodOpen1 = "Period for Payment Date is not opened yet,Can not continue. <br>"
									+ isPeriodOpen1;
							FDialog.error(form.getWindowNo(), form, "Error",
									isPeriodOpen1 + "\n" + "for Payment " + pay.getDocumentNo());
							return;
						}

						if (invPayamt.compareTo(Env.ZERO) <= 0) {
							FDialog.error(form.getWindowNo(), form, "FillMandatory",
									"Payment amount must be greater than zero for Payment " + pay.getDocumentNo());
							return;

						}

					}

				}
			}

			if (!isselection) {
				FDialog.error(form.getWindowNo(), form, "Error", "No record Selected.");
				return;
			}

			try {
				FDialog.ask(form.getWindowNo(), form, "Save Confirmation", "Do you want to Save Payment?",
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
		} catch (Exception e1) {
			e1.printStackTrace();
		}

	}

	int paymentId = 0;
	int print_ID = 0;

	private void payment_Save() {
		try {
			int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
			MDocType doc = new MDocType(Env.getCtx(), C_DocType_ID, null);
			boolean IsReceipt = true;

			Savepoint sp1 = null;
			Boolean isCommit = true;
			String info = "";
			String paymentDocNo_str_All = "";
			// trx start
			String trxName = Trx.createTrxName("CCPO");
			Trx localTrx = Trx.get(trxName, true);
			localTrx.setDisplayName(getClass().getName() + "_onSave");
			try {
				int pRows = paymentTable.getRowCount();
				ArrayList<Integer> paymentList = new ArrayList<Integer>(pRows);

				BigDecimal paymentAppliedAmt = Env.ZERO;
				for (int i = 0; i < pRows; i++) {
					// Payment line is selected
					if (((Boolean) paymentTable.getValueAt(i, 0)).booleanValue()) {

						int loc = (Integer) paymentTable.getValueAt(i, 1);
						// Payment variables
						int C_Payment_ID = (Integer) m_paymentIDList.get(loc - 1);

						MPayment pay = new MPayment(Env.getCtx(), C_Payment_ID, localTrx.getTrxName());
						if (hm.containsKey(C_Payment_ID)) {

						}

						int alloc_ID = 0;
						boolean isProcessed = false;
						if (isCommit != false) {
							isProcessed = pay.processIt(pay.DOCACTION_Complete);
							if (isProcessed && isCommit != false) {
								// pay.setDocStatus("CO");
								boolean isInvSave = pay.save();
								if (!isInvSave) {
									isCommit = false;
									info = info + "\n<font color=red size=3>Error : Payment  Not Saved.\n";
								} else {

									alloc_ID = 0;
									String sql = " select ln.c_allocationhdr_id  " + "  from C_AllocationLine ln"
											+ "	join c_allocationhdr hdr on(ln.c_allocationhdr_id=hdr.c_allocationhdr_id) "
											+ "	  where hdr.docstatus in ('DR') and hdr.isactive='Y' "
											+ " and ln.C_payment_ID = " + pay.get_ID() + "	fetch first row only ";
									alloc_ID = DB.getSQLValue(localTrx.getTrxName(), sql);

									if (alloc_ID > 0) {
										MAllocationHdr alloc = new MAllocationHdr(Env.getCtx(), alloc_ID,
												localTrx.getTrxName());

										if (alloc != null && alloc.getC_AllocationHdr_ID() > 0) {

											// ========================
											Timestamp allocDate = pay.getDateAcct();
											MAllocationLine[] aline = alloc.getLines(true);
											for (int j = 0; j < aline.length; j++) {
												MAllocationLine line = aline[j];
												if (line.getC_Invoice().getDateAcct().after(allocDate)) {
													allocDate = line.getC_Invoice().getDateAcct();
												}
											}
											alloc.setDateAcct(allocDate);
											alloc.setDateTrx(allocDate);
											if (!alloc.save()) {
												info = info
														+ "\n<font color=red size=3>Error :Allocation not completed.</font>"
														+ "" + alloc.getProcessMsg();
												isCommit = false;
											}

											String docstatus = alloc.completeIt();
											if (docstatus.equals(alloc.DOCSTATUS_Completed)) {
												alloc.setDocStatus(docstatus);
												if (!alloc.save()) {
													info = info + "Allocation header not saved" + ""
															+ alloc.getProcessMsg();
													isCommit = false;
												}
											} else {
												info = info
														+ "\n<font color=red size=3>Error :Allocation not completed.</font>"
														+ "" + alloc.getProcessMsg();
												isCommit = false;
											}
										}
									}
								}
							} else {
								isCommit = false;
								info = info + "\n<font color=red size=3>Error : Payment :" + pay.getDocumentNo()
										+ " Not Completed.\n";
							}

						}

						/*
						 * // ============== payment discount BigDecimal grandTotal = Env.ZERO; boolean
						 * isPaymentDiscountAllocated = true;
						 * 
						 * if(pay.getC_Invoice_ID() > 0) { grandTotal = pay.getPayAmt().abs(); boolean
						 * ispaymentcreated = createPaymentBonus(pay.getC_Invoice_ID() , pay, grandTotal
						 * , localTrx.getTrxName()); if(!ispaymentcreated) { isCommit = false; info =
						 * info + "\n<font color=red size=3>Error : Payment :" + pay.getDocumentNo() +
						 * " bonus not saved.\n"; } }else if(alloc_ID > 0) { MAllocationHdr alloc = new
						 * MAllocationHdr(Env.getCtx(), alloc_ID,localTrx.getTrxName());
						 * MAllocationLine[] aline = alloc.getLines(true); for (int j = 0; j <
						 * aline.length; j++) { MAllocationLine line = aline[j]; grandTotal = Env.ZERO;
						 * if(line.getC_Invoice_ID() > 0) { grandTotal = line.getAmount().abs(); boolean
						 * ispaymentcreated = createPaymentBonus(line.getC_Invoice_ID() , pay,
						 * grandTotal , localTrx.getTrxName()); if(!ispaymentcreated) { isCommit =
						 * false; info = info + "\n<font color=red size=3>Error : Payment :" +
						 * pay.getDocumentNo() + " bonus not saved.\n"; } } } }
						 */
						// end
					}
				}

				// isCommit = false;
				if (isCommit) {
					localTrx.commit();
					info = info + " Payment Document No : " + paymentDocNo_str_All;
					info = "<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"
							+ info + "</n>";
					// SessionManager.getAppDesktop().closeActiveWindow();
					FDialog.info(form.getWindowNo(), form, "Payment  saved Successfully.");
					loadBPartner();
				} else {
					localTrx.rollback();
					FDialog.info(form.getWindowNo(), form, "Payment not saved.Please try Again. <br>" + info);
					loadBPartner();
				}

			} catch (Exception ex) {
				try {
					/// trx.getConnection().rollback(sp1);
					localTrx.rollback();
					FDialog.info(form.getWindowNo(), form, "Payment not saved.Please try Again. <br>" + info);
					loadBPartner();
				} catch (Exception e1) {
					// System.out.println("Excep111"+e1.getMessage());
				}
				FDialog.info(form.getWindowNo(), form, "Payment not saved.Please try Again.");

			} finally {
				localTrx.close();
			}

		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.info(form.getWindowNo(), form, "Payment not saved.Please try Again.");
		} finally {
			if (trx != null) {
				trx.close();
				trx = null;
			}
		}
	}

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

	// @26May2024@

	private ArrayList findDiscountschemaBreakID(Timestamp dateTrx, String trxName, int BP_ID) {

		ArrayList breaklist = new ArrayList();

		MBPartner bp = new MBPartner(Env.getCtx(), BP_ID, null);

		// find discount break from BP
		String sql = " SELECT distinct brk.M_DiscountSchemaBreak_ID " + " FROM " + "	c_bp_discounts da "
				+ " join m_discountschema ds on(da.m_discountschema_id = ds.m_discountschema_id) "
				+ " join M_DiscountSchemaBreak brk on (brk.M_DiscountSchema_ID  = ds.M_DiscountSchema_ID ) " + " WHERE "
				+ "	da.c_bpartner_id =  " + BP_ID + "	AND '" + dateTrx + "' BETWEEN da.ValidFrom AND da.ValidTo "
				+ "	AND da.ValidFrom is not null AND da.ValidTo is not null "
				+ "	and brk.MinValue = 0  AND brk.MaxValue = 0  " + "	AND ds.isactive = 'Y' "
				+ " and ds.isPaymentDiscount = 'Y' " + " ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				breaklist.add(rs.getInt(1));
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		// find discount break from BP group
		sql = " SELECT distinct brk.M_DiscountSchemaBreak_ID " + " FROM " + "	M_BP_GR_discounts da "
				+ " join m_discountschema ds on(da.m_discountschema_id = ds.m_discountschema_id) "
				+ " join M_DiscountSchemaBreak brk on (brk.M_DiscountSchema_ID  = ds.M_DiscountSchema_ID ) " + " WHERE "
				+ "	da.C_BP_GROUP_ID  =  " + bp.getC_BP_Group_ID() + "	AND '" + dateTrx
				+ "' BETWEEN da.ValidFrom AND da.ValidTo "
				+ "	AND da.ValidFrom is not null AND da.ValidTo is not null "
				+ "	and brk.MinValue = 0  AND brk.MaxValue = 0  " + "	AND ds.isactive = 'Y' "
				+ " and ds.isPaymentDiscount = 'Y' " + " ";

		pstmt = null;
		rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				if (!breaklist.contains(rs.getInt(1))) {
					breaklist.add(rs.getInt(1));
				}
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		// end
		return breaklist;
	}

	private ArrayList findDiscountschemaBreak_rangeID(Timestamp payDate, String trxName, int BP_ID, Timestamp invdate) {

		ArrayList breaklist = new ArrayList();

		Calendar calendarFrom = Calendar.getInstance();
		Calendar calendarTo = Calendar.getInstance();
		calendarFrom.setTimeInMillis(invdate.getTime());
		calendarTo.setTimeInMillis(payDate.getTime());

		long dayFrom = calendarFrom.getTimeInMillis();
		long dayTo = calendarTo.getTimeInMillis();

		long timeInMil = dayTo - dayFrom;
		long totalDayInMil = (TimeUnit.DAYS.convert(timeInMil, TimeUnit.MILLISECONDS));
		BigDecimal leaveDay = BigDecimal.valueOf(totalDayInMil);

		MBPartner bp = new MBPartner(Env.getCtx(), BP_ID, null);

		// find discount break from BP
		String sql = " SELECT distinct brk.M_DiscountSchemaBreak_ID " + " FROM " + "	c_bp_discounts da "
				+ " join m_discountschema ds on(da.m_discountschema_id = ds.m_discountschema_id) "
				+ " join M_DiscountSchemaBreak brk on (brk.M_DiscountSchema_ID  = ds.M_DiscountSchema_ID ) " + " WHERE "
				+ "	da.c_bpartner_id =  " + BP_ID + "	AND '" + payDate + "' BETWEEN da.ValidFrom AND da.ValidTo "
				+ "	AND '" + leaveDay + "' BETWEEN brk.MinValue AND brk.MaxValue " + " AND   brk.MaxValue > 0 "
				+ "	AND da.ValidFrom is not null AND da.ValidTo is not null " + "	AND ds.isactive = 'Y' "
				+ " and ds.isPaymentDiscount = 'Y' " + " ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				breaklist.add(rs.getInt(1));
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		// find discount break from BP group
		sql = " SELECT distinct brk.M_DiscountSchemaBreak_ID " + " FROM " + "	M_BP_GR_discounts da "
				+ " join m_discountschema ds on(da.m_discountschema_id = ds.m_discountschema_id) "
				+ " join M_DiscountSchemaBreak brk on (brk.M_DiscountSchema_ID  = ds.M_DiscountSchema_ID ) " + " WHERE "
				+ "	da.C_BP_GROUP_ID  =  " + bp.getC_BP_Group_ID() + "	AND '" + payDate
				+ "' BETWEEN da.ValidFrom AND da.ValidTo " + "	AND '" + leaveDay
				+ "' BETWEEN brk.MinValue AND brk.MaxValue " + " AND   brk.MaxValue > 0 "
				+ "	AND da.ValidFrom is not null AND da.ValidTo is not null " + "	AND ds.isactive = 'Y' "
				+ " and ds.isPaymentDiscount = 'Y' " + " ";

		pstmt = null;
		rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				if (!breaklist.contains(rs.getInt(1))) {
					breaklist.add(rs.getInt(1));
				}
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		// end
		return breaklist;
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

	private int getchargeID() {
		int bonusCharge_ID = 0;
		String sql = "Select C_Charge_ID " + " from C_Charge " + " where isActive='Y'"
				+ " and lower(name) like 'product bonus'";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				bonusCharge_ID = rs.getInt(1);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return bonusCharge_ID;
	}
	// end

} // VAllocation