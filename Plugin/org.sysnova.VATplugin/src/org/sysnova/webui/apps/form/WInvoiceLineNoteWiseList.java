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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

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
import org.adempiere.webui.component.Window;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.event.ValueChangeEvent;

import org.adempiere.webui.window.Dialog;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MDiscountSchemaBreak;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MUOM;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.sysnova.model.MInvoiceExt;
import org.sysnova.model.MInvoiceLineExt;
import org.sysnova.model.MProductExt;
import org.sysnova.model.X_T_CPC;
import org.sysnova.model.X_T_CustomsHouses;
import org.sysnova.model.X_T_HSCode;
import org.sysnova.model.X_T_ReturnFormData;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Radio;
import org.adempiere.webui.apps.AEnv;

public class WInvoiceLineNoteWiseList extends Window implements EventListener, ValueChangeListener {

	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WInvoiceLineNoteWiseList.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList invList = new ArrayList();
	private ArrayList invIDList = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

	private Groupbox grpSelectionPanel = new Groupbox();

	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName = "WInvoiceLineNoteWiseList";

	int orgID = 0;
	int m_C_BPartner_ID = 0;

	private String info = "";

	Grid productLayout = new Grid();

	Grid grptotalPanelLayout = new Grid();
	Rows productRows = grptotalPanelLayout.newRows();
	Row productRow = null;
	Row productColRow = null;

	private Groupbox grpdetailsPanel = new Groupbox();
	Panel parameterPanel = new Panel();
	Panel summaryListPanel = new Panel();
	Panel totalPanel = new Panel();

	// =====Schedule Info========
	private Label orgLabel = new Label();
	private WEditor orgField;

	private Label soLabel = new Label("Note No");
	private Label soField = new Label();

	private Label grandTotalLabel = new Label("Grand Total");
	private Label grandTotalField = new Label();

	private Label trxOrgLabel = new Label("Trx Org");
	private Listbox trxOrgField = new Listbox();

	private Label activityLabel = new Label("Activity");
	private Listbox activityField = new Listbox();

	private Label soDateLabel = new Label("Invoice Date");
	private WDateEditor soDateField = new WDateEditor();

	private Label bpartnerLabel = new Label("Business Partner");
	private WSearchEditor bpartnerField = null;

	int C_Bank_Account_ID = 0;
	int C_Activity_ID = 0;
	int AD_TrxOrg_ID = 0;
	int C_Charge_ID = 0;
	int AD_Org_ID = 0;
	int C_BPartner_ID = 0;
	BigDecimal actualPayAmt = Env.ZERO;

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
	int m_noteNo = 0;
	private int m_WindowNo;
	ArrayList prevlineMap = new ArrayList();

	// ==================================
	private ArrayList shipQtyList = new ArrayList();
	Panel HeaderPanel = new Panel();
	Grid entryPanelLayout = new Grid();
	Rows productRows1 = entryPanelLayout.newRows();
	Row productColRow1 = null;

	private Groupbox grpTotalPanel = new Groupbox();
	Panel TotalparameterPanel = new Panel();
	Grid TotalPanelLayout = new Grid();
	Rows TotalproductRows1 = TotalPanelLayout.newRows();
	Row TotalproductColRow1 = null;

	private BigDecimal totalAmount = Env.ZERO;
	private BigDecimal totalSDAmount = Env.ZERO;
	private BigDecimal totalVATAmount = Env.ZERO;
	private BigDecimal totalAssessableValue = Env.ZERO;
	private BigDecimal totalBaseValue = Env.ZERO;
	private BigDecimal ATAmt = Env.ZERO;

	BigDecimal linetotalAmount = Env.ZERO;
	BigDecimal linetotalSDAmount = Env.ZERO;
	BigDecimal linetotalVATAmount = Env.ZERO;
	BigDecimal linetotalATAmount = Env.ZERO;

	private Label totalAmountField = new Label();
	private Label totalSDAmountField = new Label();
	private Label totalVATAmountField = new Label();
	// private Label totalAssessableValueField = new Label();
	// private Label totalBaseValueField = new Label();
	// private Label totalATField = new Label();

	String m_lbl = "";
	private Label noteNameLbl = new Label("Note");
	private Label noteNameField = new Label();
	private int m_C_Period_ID = 0;
	private int m_AD_Org_ID = 0;
	private ArrayList periodList = new ArrayList();
	private ArrayList changedperiodList = new ArrayList();
	int noMonths = 0;
	MPeriod pr = null;

	boolean isPeriodChanged = false;
	int AD_Client_ID = 0;
	SimpleDateFormat formatter11 = new SimpleDateFormat("yyyy/MM/dd");

	private Label createdQLabel = new Label("Date Range");
	private Datebox createdQFrom = new Datebox();
	private Datebox createdQTo = new Datebox();

	String m_banglaNote = "";
	String m_banglaLbl = "";
	int m_language = 0;

	public WInvoiceLineNoteWiseList() {
	}

	public WInvoiceLineNoteWiseList(int window_no, int noteNo, String lbl, int C_Period_ID, int AD_Org_ID,
			ArrayList lMap, int language, String banglaNote, String banglaLbl) {
		m_WindowNo = window_no;
		m_noteNo = noteNo;
		prevlineMap = lMap;
		m_lbl = lbl;
		m_C_Period_ID = C_Period_ID;
		m_AD_Org_ID = AD_Org_ID;
		m_banglaNote = banglaNote;
		m_banglaLbl = banglaLbl;
		m_language = language;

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
	ArrayList billInv_List = new ArrayList();

	protected void initForm() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
			createMainPanel();
			createSelectionPanel();
			getTotaldata();
			if (PayCount <= 200) {
				viewInvData();
			}
			// viewInvData();
			updateInvGrandTotal();
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init

	private int PayCount = 0;

	private void getTotaldata() {
		totalAmount = Env.ZERO;
		totalSDAmount = Env.ZERO;
		totalVATAmount = Env.ZERO;
		PayCount = 0;

		String sql = "Select  " + " (case when cil.noteno = 15 "
				+ "			then coalesce(sum(cil.AssessableValue+cil.CustomsDutyAmt+cil.RegulatoryDutyAmt+cil.SupplementaryDutyAmt), 0)"
				+ "   else coalesce(sum(cil.linenetamt), 0) end) linenetamt "
				+ "		, (case when cil.noteno = 15 then coalesce(sum(cil.vatamt), 0) else coalesce(sum(cil.taxamt), 0) end ) taxamt   "
				+ ", coalesce(sum( cil.supplementarydutyamt ),0) supplementarydutyamt " + " , count(ci.c_invoice_ID )  "
				+ " from C_Invoice ci  " + " join C_InvoiceLine cil on ( ci.c_invoice_ID = cil.c_invoice_ID ) "
				+ " where cil.noteno= " + m_noteNo + " and cil.isActive='Y' " + "  and ci.ad_org_ID =  " + m_AD_Org_ID
				+ " and  ci.docstatus in ('CO','CL') " + " and cil.ITCDate::date between  '" + pr.getStartDate()
				+ "'::date " + " and '" + pr.getEndDate() + "'::date  "
				/*
				 * + " and cil.ITCDate::date between" + "	 date_trunc('month', '" +
				 * pr.getStartDate() + "'::date-interval '" + noMonths + " months')::date " +
				 * " and '" + pr.getEndDate() + "'::date  "
				 */
				+ " group by cil.noteno";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				totalAmount = rs.getBigDecimal(1);
				totalVATAmount = rs.getBigDecimal(2);
				totalSDAmount = rs.getBigDecimal(3);
				PayCount = rs.getInt(4);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		// update data
		totalAmountField.setValue("" + totalAmount);
		totalVATAmountField.setValue("" + totalVATAmount);
		totalSDAmountField.setValue("" + totalSDAmount);
		// totalAssessableValueField.setValue("" + totalAmount);
		// totalBaseValueField.setValue("" + totalAmount);
		// end

	}

	private void viewInvData() {
		addOrderLine();
		billInv_List.clear();
		linetotalAmount = Env.ZERO;
		linetotalSDAmount = Env.ZERO;
		linetotalVATAmount = Env.ZERO;
		linetotalATAmount = Env.ZERO;
		billInv_List = getInvoiceLine();
		for (int i = 0; i < billInv_List.size(); i++) {
			Vector line = (Vector) billInv_List.get(i);
			addOrderLineDetail(i + 1, line);
		}
	}

	private ArrayList getInvoiceLine() {
		ArrayList data1 = new ArrayList();
		String extq = "";
		if (m_C_BPartner_ID > 0) {
			extq = extq + " and ci.C_BPartner_ID = " + m_C_BPartner_ID + " ";
		}

		Date date = null;
		Date dateto = null;
		String additionalQuery = "";
		Timestamp createdFrom = null;
		Timestamp createdTo = null;
		boolean isrange = false;
		if (createdQFrom.getValue() != null && createdQTo.getValue() != null) {
			date = createdQFrom.getValue();
			createdFrom = new Timestamp(date.getTime());
			date = createdQTo.getValue();
			createdTo = new Timestamp(date.getTime());
			extq = extq + " and ci.DateAcct::date  between '" + createdFrom + "'::date and '" + createdTo + "'::date  ";
			isrange = true;
		}

		String sql = "Select cil.C_InvoiceLine_ID " + " ,(select cp.c_period_ID from c_period cp where AD_Client_ID = "
				+ AD_Client_ID + " and coalesce( cil.ITCDate::date,ci.ChallanDate::date,ci.dateAcct::date ) "
				+ " between startdate::date and enddate::date ) periodID "
				+ " ,(select cp.c_period_ID from c_period cp where AD_Client_ID = " + AD_Client_ID
				+ " and coalesce( ci.ChallanDate::date,ci.dateAcct::date )::date+INTERVAL'4 months' "
				+ " between startdate::date and enddate::date ) lastperiodID " + " from C_Invoice ci  "
				+ " join C_InvoiceLine cil on ( ci.c_invoice_ID = cil.c_invoice_ID ) " + " where cil.noteno= "
				+ m_noteNo + " and cil.isActive='Y' " + " and  ci.docstatus in ('CO','CL') " + " and ci.AD_Org_ID = "
				+ m_AD_Org_ID + " and cil.ITCDate::date between '" + pr.getStartDate() + "'::date and '"
				+ pr.getEndDate() + "'::date "
				// + " and cil.ITCDate::date between '" + pr.getStartDate()+ "'::date and '" +
				// pr.getEndDate() + "'::date+INTERVAL'4 months' "
				/*
				 * + " and cil.ITCDate::date between" + "	 date_trunc('month', '" +
				 * pr.getStartDate() + "'::date-interval '" + noMonths + " months')::date " +
				 * " and '" + pr.getEndDate() + "'::date  "
				 */
				+ extq + " order by coalesce( ci.ChallanDate::date,ci.dateAcct::date )";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				// data1.add(rs.getInt(1));
				Vector line = new Vector();
				line.add(rs.getInt(1));
				line.add(rs.getInt(2));
				line.add(rs.getInt(3));
				data1.add(line);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return data1;
	}

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */
	KeyNamePair[] PeriodKeyNamePair = null;

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		// Org
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		// BPartner
		int AD_Column_ID = 2893; // C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerField = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerField.addValueChangeListener(this);

		df.setMinimumFractionDigits(2);

		String extQ = "select coalesce (nomonths,0) from t_binsetup tb WHERE  tb.ad_org_ID = " + m_AD_Org_ID
				+ " and isactive ='Y' fetch first row only ";
		noMonths = DB.getSQLValue(null, extQ);
		pr = new MPeriod(Env.getCtx(), m_C_Period_ID, null);

		PeriodKeyNamePair = getITCPeriod();

	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		orgLabel.setValue("Org");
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

		MPeriod pr = new MPeriod(Env.getCtx(), m_C_Period_ID, null);
		row1.appendCellChild(new Label("Period"), 1);
		row1.appendCellChild(new Label("" + pr.getName()), 2);

		row1.appendCellChild(soLabel, 1);
		row1.appendCellChild(soField, 2);
		soField.setValue("" + m_noteNo);
		if (m_language == 1) {
			soField.setValue("" + m_banglaNote);
			soField.setStyle("font-size:15px");
		}

		row1.appendCellChild(noteNameLbl, 1);
		row1.appendCellChild(noteNameField, 2);
		noteNameField.setValue(m_lbl);
		if (m_language == 1) {
			noteNameField.setValue("" + m_banglaLbl);
			noteNameField.setStyle("font-size:15px");
		}

		row1.appendCellChild(bpartnerLabel, 1);
		row1.appendCellChild(bpartnerField.getComponent(), 2);

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

		row1.appendCellChild(createdQLabel, 1);
		Hbox hbox = new Hbox();
		hbox.appendChild(createdQFrom);
		hbox.appendChild(createdQTo);
		row1.appendCellChild(hbox, 5);
		createdQFrom.addEventListener(Events.ON_CHANGE, this);
		createdQTo.addEventListener(Events.ON_CHANGE, this);

		row1.appendCellChild(new Label("Total value"), 1);
		row1.appendCellChild(totalAmountField, 2);

		row1.appendCellChild(new Label("Total VAT"), 1);
		row1.appendCellChild(totalVATAmountField, 2);

		row1.appendCellChild(new Label("Total SD"), 1);
		row1.appendCellChild(totalSDAmountField, 2);

		// row1.appendCellChild(new Label(""),3);

		confirmPanel.setEnabled("Ok", true);

	} // createSelectionPanel

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		this.getChildren().clear();

		m_selectionList.clear();
		shipQtyList.clear();
		this.appendChild(grpSelectionPanel);
		this.setTooltiptext("www.sysnova.com");

		Caption c1 = new Caption("Invoice");
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("background-color:#F5FFFA");

		Caption title2 = new Caption("Invoice Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		// grpdetailsPanel.appendChild(title2);
		grpdetailsPanel
				.setStyle("height:67%; width:99%;left:0%;position:absolute; overflow:auto;background-color:#F5FFFA");
		this.appendChild(grpdetailsPanel);

		grpTotalPanel.setStyle(
				"height:9%; width:99%;top:83% ;left:0%;position:absolute; overflow:auto;background-color:#F5FFFA");
		this.appendChild(grpTotalPanel);

		confirmPanel.setStyle("height:30px; width:12.5%;top:92%; position:absolute; right:2%;overflow:auto");
		this.appendChild(confirmPanel);
		this.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);

	} // createMainPanel

	public void addOrderLine() {
		if (productColRow != null) {
			productColRow.getChildren().clear();
		}
		if (productRows != null) {
			productRows.getChildren().clear();
		}
		if (productRow != null) {
			productRow.getChildren().clear();
		}
		if (productColRow1 != null) {
			productColRow1.getChildren().clear();
		}
		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}

		grpdetailsPanel.getChildren().clear();
		m_selectionList.clear();
		invList.clear();
		invIDList.clear();
		hm.clear();
		shipQtyList.clear();
		periodList.clear();

		Caption title2 = new Caption("Invoice Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		// grpdetailsPanel.appendChild(title2);

		HeaderPanel.appendChild(entryPanelLayout);
		HeaderPanel.setStyle("height:50px;width:100%;");
		grpdetailsPanel.appendChild(HeaderPanel);

		grpdetailsPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:78%; width:99%;position:absolute; overflow:auto;");
		summaryListPanel.appendChild(grptotalPanelLayout);

		productColRow = productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		productColRow1 = productRows1.newRow();
		productColRow1.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t = new Label("");

		// for note 3,4,5,7,10,12,14,18,19,20 and 21
		if (m_language != 0
				&& (m_noteNo == 3 || m_noteNo == 4 || m_noteNo == 5 || m_noteNo == 7 || m_noteNo == 10 || m_noteNo == 12
						|| m_noteNo == 14 || m_noteNo == 18 || m_noteNo == 19 || m_noteNo == 20 || m_noteNo == 21)) {

			t = new Label("SL No.");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("ক্রমিক নং");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 1);

			t = new Label("Goods / Service Commercial Description");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("পণ্য/সেবার বাণিজ্যিক বর্ণনা");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 3);

			t = new Label("Goods/Service Code");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("পন্য/সেবার কোড");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 2);

			t = new Label("Goods/Service Name");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("পন্য/সেবার নাম");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 3);

			t = new Label("Value (a)");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("মূল্য (ক)");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 2);

			t = new Label("SD (b)");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("সম্পূরক শুল্ক (খ)");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 2);

			t = new Label("VAT (c)");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("মূল্য সংযোজন কর (গ)");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 2);

			t = new Label("Notes");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("মন্তব্য");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 3);

		} else if (m_language != 0) {
			t = new Label("SL No.");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("ক্রমিক নং");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 1);

			t = new Label("Bill of Entry No./Challan No.");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("বিল অব এন্ট্রি/চালানপত্র নম্বর");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 2);

			t = new Label("Date");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("তারিখ");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 2);

			t = new Label("BoE Office Code(Customs House Code)");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("বিওই অফিস কোড (কাস্টমস হাউস কোড)");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 2);
			
			t = new Label("Item NO");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("আইটেম নাম্বার");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 1);

			t = new Label("CPC Code");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("সিপিসি কোড");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 4);

			t = new Label("Goods / Service Commercial Description");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("পণ্য/সেবার বাণিজ্যিক বর্ণনা");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 3);

			t = new Label("Goods/Service Code");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("পন্য/সেবার কোড");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 2);

			t = new Label("Goods/Service Name");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("পন্য/সেবার নাম");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 3);

			t = new Label("Assessable Value");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("নির্ধারিত মূল্য");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 2);

			t = new Label("Base Value of VAT* (a)");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("ভ্যাটের ভিত্তি মূল্য(ক)");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 2);

			t = new Label("SD (b)");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("সম্পূরক শুল্ক (খ)");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 2);

			t = new Label("VAT (c)");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("মূল্য সংযোজন কর (গ)");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 2);

			t = new Label("AT");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("অগ্রিম কর");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 2);

			t = new Label("Notes");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("মন্তব্য");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 3);

			HeaderPanel.setStyle("height:80px;width:100%;");
			summaryListPanel.setStyle("height:78%; width:99%;position:absolute; overflow:auto;");
		} else {
			t = new Label("Select");
			t.setStyle("font-weight:bold;color:blue");

			t = new Label("Challan No");
			t.setStyle("font-weight:bold;color:blue");
			productColRow1.appendCellChild(t, 2);

			t = new Label("Challan Date/Receive Date");
			t.setStyle("font-weight:bold;color:blue");
			productColRow1.appendCellChild(t, 2);

			t = new Label("Business Partner");
			t.setStyle("font-weight:bold;color:blue");
			productColRow1.appendCellChild(t, 2);

			t = new Label("Line No");
			t.setStyle("font-weight:bold;color:blue");
			productColRow1.appendCellChild(t, 1);

			t = new Label("Product");
			t.setStyle("font-weight:bold;color:blue");
			productColRow1.appendCellChild(t, 3);

			t = new Label("Product Name");
			t.setStyle("font-weight:bold;color:blue");
			// productColRow1.appendCellChild(t, 3);

			t = new Label("UOM");
			t.setStyle("font-weight:bold;color:blue");
			productColRow1.appendCellChild(t, 1);

			t = new Label("Rate");
			t.setStyle("font-weight:bold;color:blue");
			productColRow1.appendCellChild(t, 2);

			t = new Label("Order Qty");
			t.setStyle("font-weight:bold;color:blue");
			productColRow1.appendCellChild(t, 2);

			t = new Label("Amount");
			t.setStyle("font-weight:bold;color:blue");
			productColRow1.appendCellChild(t, 2);

			t = new Label("VAT (%)/Tariff Rate");
			t.setStyle("font-weight:bold;color:blue");
			productColRow1.appendCellChild(t, 2);

			t = new Label("VAT Amt");
			t.setStyle("font-weight:bold;color:blue");
			productColRow1.appendCellChild(t, 2);

			t = new Label("SD Amt");
			t.setStyle("font-weight:bold;color:blue");
			productColRow1.appendCellChild(t, 2);

			if (m_noteNo >= 10 && m_noteNo <= 23) {
				t = new Label("ITC Period");
				t.setStyle("font-weight:bold;color:blue");
				productColRow1.appendCellChild(t, 2);
			}

		}
	}

	int cnt = 0;
	int T_CPC_ID = 0;

	private void addOrderLineDetail(int sl, Vector line) {
		T_CPC_ID = 0;
		int invline_ID = (Integer) line.get(0);
		int existingPr_ID = (Integer) line.get(1);
		int lastPr_ID = (Integer) line.get(2);

		productColRow = productRows.newRow();
		if (sl % 2 == 0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");

		cb = new Checkbox();
		cb.setSelected(true);
		cb.setEnabled(false);
		cb.addActionListener(this);

		MInvoiceLineExt ol = new MInvoiceLineExt(Env.getCtx(), invline_ID, null);
		MInvoiceExt mi = new MInvoiceExt(Env.getCtx(), ol.getC_Invoice_ID(), null);
		MProductExt mp = new MProductExt(Env.getCtx(), ol.getM_Product_ID(), null);

		String aa = "";
		Label t = new Label(aa);
		// for note 3,4,5,7,10,12,14,18,19,20 and 21
		if (m_language != 0
				&& (m_noteNo == 3 || m_noteNo == 4 || m_noteNo == 5 || m_noteNo == 7 || m_noteNo == 10 || m_noteNo == 12
						|| m_noteNo == 14 || m_noteNo == 18 || m_noteNo == 19 || m_noteNo == 20 || m_noteNo == 21)) {

			aa = "" + sl;
			t = new Label(aa);
			productColRow.appendCellChild(t, 1);

			aa = "";
			if (mp.getCustomsTariffNumber_ID() > 0) {
				X_T_HSCode hscode = new X_T_HSCode(Env.getCtx(), mp.getCustomsTariffNumber_ID(), null);
				aa = "" + hscode.getName();
				t = new Label(aa);
				productColRow.appendCellChild(t, 3);

				aa = "" + hscode.getValue();
				t = new Label(aa);
				productColRow.appendCellChild(t, 2);
			} else {

				aa = "";
				t = new Label(aa);
				productColRow.appendCellChild(t, 3);

				aa = "";
				t = new Label(aa);
				productColRow.appendCellChild(t, 2);
			}

			aa = String.valueOf(mp.getName());
			t = new Label(aa);
			productColRow.appendCellChild(t, 3);

			if (m_noteNo == 15)
				aa = "" + (ol.getAssessableValue().add(ol.getCustomsDutyAmt()).add(ol.getSupplementaryDutyAmt())
						.add(ol.getRegulatoryDutyAmt()));
			else
				aa = "" + ol.getLineNetAmt();

			t = new Label(aa);
			productColRow.appendCellChild(t.rightAlign(), 2);

			aa = "" + ol.getSupplementaryDutyAmt();
			t = new Label(aa);
			productColRow.appendCellChild(t.rightAlign(), 2);

			if (m_noteNo == 15)
				aa = "" + ol.getVATAmt();
			else
				aa = "" + ol.getTaxAmt();
			t = new Label(aa);
			productColRow.appendCellChild(t.rightAlign(), 2);

			aa = "";
			if (ol.getDescription() != null)
				aa = "" + ol.getDescription();
			t = new Label(aa);
			productColRow.appendCellChild(t.rightAlign(), 3);

		} else if (m_language != 0) { // for note 1,2,11,13,15,17 and 22

			aa = "" + sl;
			t = new Label(aa);
			productColRow.appendCellChild(t, 1);

			aa = "";
			if (mi.get_Value("BillNo") != null)
				aa = "" + mi.get_Value("BillNo");
			t = new Label(aa);
			productColRow.appendCellChild(t, 2);

			aa = "";
			if (mi.getChallanDate() != null)
				aa = String.valueOf(formatter11.format(mi.getChallanDate()));
			else
				aa = String.valueOf(formatter11.format(mi.getLCDate()));
			t = new Label(aa);
			productColRow.appendCellChild(t, 2);

			aa = "";
			if (mi.getT_CustomsHouses_ID() > 0) {
				X_T_CustomsHouses custom = new X_T_CustomsHouses(Env.getCtx(), mi.getT_CustomsHouses_ID(), null);
				aa = "" + custom.getValue() + "_" + custom.getName();
			}
			t = new Label(aa);
			productColRow.appendCellChild(t, 2);
			
			aa = ""+ol.getLine()/10;
			t = new Label(aa);
			productColRow.appendCellChild(t, 1);

			aa = "";
			if (mi.get_Value("T_CPC_ID") != null) {
				T_CPC_ID = (Integer) mi.get_Value("T_CPC_ID");
				X_T_CPC cpc = new X_T_CPC(Env.getCtx(), T_CPC_ID, null);
				aa = "" + cpc.getValue() + "_" + cpc.getName();
			}
			t = new Label(aa);
			productColRow.appendCellChild(t, 4);

			aa = "";
			if (mp.getCustomsTariffNumber_ID() > 0) {
				X_T_HSCode hscode = new X_T_HSCode(Env.getCtx(), mp.getCustomsTariffNumber_ID(), null);
				aa = "" + hscode.getName();
				t = new Label(aa);
				productColRow.appendCellChild(t, 3);

				aa = "" + hscode.getValue();
				t = new Label(aa);
				productColRow.appendCellChild(t, 2);
			} else {

				aa = "";
				t = new Label(aa);
				productColRow.appendCellChild(t, 3);

				aa = "";
				t = new Label(aa);
				productColRow.appendCellChild(t, 2);
			}

			aa = String.valueOf(mp.getName());
			t = new Label(aa);
			productColRow.appendCellChild(t, 3);

			if (m_noteNo == 15)
				aa = "" + (ol.getAssessableValue().add(ol.getCustomsDutyAmt()).add(ol.getSupplementaryDutyAmt())
						.add(ol.getRegulatoryDutyAmt()));
			else
				aa = "" + ol.getLineNetAmt();

			t = new Label(aa);
			productColRow.appendCellChild(t.rightAlign(), 2);

			if (m_noteNo == 15)
				aa = "" + (ol.getAssessableValue().add(ol.getCustomsDutyAmt()).add(ol.getSupplementaryDutyAmt())
						.add(ol.getRegulatoryDutyAmt()));
			else
				aa = "" + ol.getLineNetAmt();

			t = new Label(aa);
			productColRow.appendCellChild(t.rightAlign(), 2);

			aa = "" + ol.getSupplementaryDutyAmt();
			t = new Label(aa);
			productColRow.appendCellChild(t.rightAlign(), 2);

			if (m_noteNo == 15)
				aa = "" + ol.getVATAmt();
			else
				aa = "" + ol.getTaxAmt();
			t = new Label(aa);
			productColRow.appendCellChild(t.rightAlign(), 2);

			aa = "";
			if (ol.getAdvanceTaxAmt() != null) {
				aa = "" + ol.getAdvanceTaxAmt();
			}
			t = new Label(aa);
			productColRow.appendCellChild(t.rightAlign(), 2);

			aa = "";
			if (ol.getDescription() != null)
				aa = "" + ol.getDescription();
			t = new Label(aa);
			productColRow.appendCellChild(t.rightAlign(), 3);

		} else {

			if (!mi.isSOTrx() && mi.getChallanNo() != null)
				aa = String.valueOf(mi.getChallanNo());
			if (mi.isSOTrx() && mi.get_Value("MushakNo") != null)
				aa = String.valueOf(mi.get_Value("MushakNo"));

			t = new Label(aa);
			productColRow.appendCellChild(t, 2);

			aa = "";
			if (mi.getChallanDate() != null)
				aa = String.valueOf(formatter11.format(mi.getChallanDate()));
			else
				aa = String.valueOf(formatter11.format(mi.getDateAcct()));
			t = new Label(aa);
			productColRow.appendCellChild(t, 2);

			aa = "";
			aa = mi.getC_BPartner().getValue() + "_" + mi.getC_BPartner().getName();
			t = new Label(aa);
			productColRow.appendCellChild(t, 2);

			aa = String.valueOf(ol.getLine());
			t = new Label(aa);
			productColRow.appendCellChild(t, 1);

			aa = String.valueOf(mp.getValue() + "_" + mp.getName());
			productColRow.appendCellChild(new Label(aa), 3);

			aa = String.valueOf(mp.getName());
			// productColRow.appendCellChild(new Label(aa), 3);

			MUOM uom = new MUOM(Env.getCtx(), ol.getC_UOM_ID(), null);
			aa = String.valueOf(uom.getUOMSymbol());
			t = new Label(aa);
			t.setStyle("text-align: center");
			productColRow.appendCellChild(t, 1);

			aa = "" + df.format(ol.getPriceEntered());
			productColRow.appendCellChild(new Label(aa).rightAlign(), 2);

			aa = "" + ol.getQtyEntered();
			productColRow.appendCellChild(new Label(aa).rightAlign(), 2);

			if (m_noteNo == 15)
				aa = "" + (ol.getAssessableValue().add(ol.getCustomsDutyAmt()).add(ol.getSupplementaryDutyAmt())
						.add(ol.getRegulatoryDutyAmt()));
			else
				aa = "" + ol.getLineNetAmt();

			productColRow.appendCellChild(new Label(aa).rightAlign(), 2);

			aa = "" + ol.getValueAddedTax();
			productColRow.appendCellChild(new Label(aa).rightAlign(), 2);

			if (m_noteNo == 15)
				aa = "" + ol.getVATAmt();
			else
				aa = "" + ol.getTaxAmt();
			productColRow.appendCellChild(new Label(aa).rightAlign(), 2);

			aa = "" + ol.getSupplementaryDutyAmt();
			productColRow.appendCellChild(new Label(aa).rightAlign(), 2);

			aa = "" + ol.getVDSAmt();
			// productColRow.appendCellChild(new Label(aa).rightAlign(), 2);

			cnt = 1;
			Listbox periodField = new Listbox();
			periodField.setRows(1);
			periodField.setMold("select");
			for (int i = 0; i < PeriodKeyNamePair.length; i++) {
				// if(PeriodKeyNamePair[i].getKey() >= existingPr_ID && cnt <=5 ) {
				if (PeriodKeyNamePair[i].getKey() >= existingPr_ID && PeriodKeyNamePair[i].getKey() <= lastPr_ID) {
					periodField.appendItem(PeriodKeyNamePair[i].getName(), PeriodKeyNamePair[i]);
					cnt++;
				}
			}

			if (m_noteNo >= 10 && m_noteNo <= 23) {
				productColRow.appendCellChild(periodField, 2);
			}

			periodField.addEventListener(Events.ON_SELECT, this);
			ZKUpdateUtil.setWidth(periodField, "100%");
			periodList.add(periodField);

			// update existing period
			if (existingPr_ID > 0) {
				MPeriod pr = new MPeriod(Env.getCtx(), existingPr_ID, null);
				periodField.setValue(pr.getName());
			}
		}

		//
		if (m_noteNo == 15)
			linetotalAmount = linetotalAmount.add(ol.getAssessableValue().add(ol.getCustomsDutyAmt())
					.add(ol.getSupplementaryDutyAmt()).add(ol.getRegulatoryDutyAmt()));
		else
			linetotalAmount = linetotalAmount.add(ol.getLineNetAmt());

		linetotalSDAmount = linetotalSDAmount.add(ol.getSupplementaryDutyAmt());

		if (m_noteNo == 15)
			linetotalVATAmount = linetotalVATAmount.add(ol.getVATAmt());
		else
			linetotalVATAmount = linetotalVATAmount.add(ol.getTaxAmt());

		linetotalATAmount = linetotalATAmount.add(ol.getAdvanceTaxAmt());

	} // addDisplay

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	HashMap lineMap = new HashMap();

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			enableOK();

		} // JCheckBox or JRadioButton
		else if (source instanceof Label) {
		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			if (isPeriodChanged) {
				updateData();
			} else {
				createAmountList();
			}
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			createAmountList();
			dispose();
		} else if (periodList.contains(source)) {
			isPeriodChanged = true;
			int loc = periodList.indexOf(source);
			changedperiodList.add(loc);
		} else if (source == createdQFrom || source == createdQTo) {
			viewInvData();
			updateInvGrandTotal();
		}
	}

	private void updateData() {
		// TODO Auto-generated method stub
		boolean isCommit = true;

		try {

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
				FDialog.info(m_WindowNo, this, info + "<br>" + "Data Not Save");
				return;
			}

			if (trx.isActive()) {

				//
				int C_Period_ID = 0;
				int loc = -1;
				for (int i = 0; i < changedperiodList.size(); i++) {
					loc = (Integer) changedperiodList.get(i);
					C_Period_ID = 0;
					Listbox changedperiodfield = (Listbox) periodList.get(loc);
					ListItem listitemLocator = changedperiodfield.getSelectedItem();
					Object locatorFieldvalue = null;
					KeyNamePair locatorFieldKeyNamePair = null;
					if (listitemLocator != null) {
						locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
						locatorFieldvalue = locatorFieldKeyNamePair.getKey();
						C_Period_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
					}

					if (C_Period_ID > 0) {
						MPeriod pr = new MPeriod(Env.getCtx(), C_Period_ID, get_TrxName());
						Vector line = (Vector) billInv_List.get(loc);
						int invline_ID = (Integer) line.get(0);
						int existingPr_ID = (Integer) line.get(1);

						MInvoiceLineExt ol = new MInvoiceLineExt(Env.getCtx(), invline_ID, get_TrxName());
						ol.setITCDate(pr.getEndDate());
						if (!ol.save()) {
							info = info
									+ "<br><font color=red>Error: Invoice Line not updated. Please try again.</font>";
						} else {
							if (existingPr_ID != C_Period_ID) {

								if (m_noteNo == 15)
									totalAmount = totalAmount
											.subtract(ol.getAssessableValue().add(ol.getCustomsDutyAmt())
													.add(ol.getSupplementaryDutyAmt()).add(ol.getRegulatoryDutyAmt()));
								else
									totalAmount = totalAmount.subtract(ol.getLineNetAmt());

								totalSDAmount = totalSDAmount.subtract(ol.getSupplementaryDutyAmt());

								if (m_noteNo == 15)
									totalVATAmount = totalVATAmount.subtract(ol.getVATAmt());
								else
									totalVATAmount = totalVATAmount.subtract(ol.getTaxAmt());

							}
						}
					}
				}

				// commit.........
				if (isCommit) {
					trx.commit();
					isSave = true;
					FDialog.info(m_WindowNo, this, "Data Updated");
				} else {
					isSave = false;
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
					info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
				}

			} else { // Transaction is not active
				isSave = false;
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>";
			}
		} catch (Exception e) {
			isSave = false;
			try {
				trx.rollback();
			} catch (Exception e1) {
				info = info + "<br><font color=red>Error: " + e1.getMessage() + "</font>";
			}
			System.out.println("Transaction has rollbacked");
			info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
		} finally {
			if (trx != null)
				trx.close();
			trx = null;
		}
		createAmountList();
	}

	Vector amountData = new Vector();

	private void createAmountList() {

		amountData.clear();

		amountData.add(totalAmount);
		if (m_noteNo == 21 || m_noteNo == 22)
			totalVATAmount = Env.ZERO;
		amountData.add(totalVATAmount);
		amountData.add(totalSDAmount);

		dispose();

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

	ArrayList dataList = new ArrayList();

	private void payment_isCheck() {

	}

	private BigDecimal getavailableQty(int m_pro_ID, int warehouse_ID) {
		StringBuffer sql = new StringBuffer("");
		BigDecimal qty = Env.ZERO;

		sql.append("SELECT coalesce(sum(s.qtyonhand) ,0) AS QtyAvailable"
				+ " FROM M_Storageonhand s join  M_Locator ml on (s.m_locator_id=ml.M_Locator_ID) "
				+ " WHERE s.M_Product_ID =" + m_pro_ID + " AND ml.M_Warehouse_ID = " + warehouse_ID + "");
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

	private void cmd_selection(Object source) {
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

		if (name.equals("C_BPartner_ID")) {
			m_C_BPartner_ID = 0;
			if (value != null) {
				bpartnerField.setValue(value);
				m_C_BPartner_ID = ((Integer) value).intValue();
			}

			viewInvData();
			updateInvGrandTotal();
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

	public int getStatusID() {
		return statusID;
	}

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

	public ArrayList getList() {
		return dataList;
	}

	private BigDecimal getQtyInIPShip(int m_pro_ID, int warehouse_ID) {
		StringBuffer sql = new StringBuffer("");

		BigDecimal qty = Env.ZERO;

		sql.append("select " + "	coalesce (sum(mi.movementqty),0) " + "from  " + "	m_inoutline mi  "
				+ "	join m_inout mi2 on(mi2.m_inout_id = mi.m_inout_id) " + "where  " + "	mi2.docstatus ='IP'  "
				+ "	and mi.m_product_id  = " + m_pro_ID + " " + "	and mi2.m_warehouse_id = " + warehouse_ID + "");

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

	private BigDecimal getQtyInIPShip2(int m_pro_ID, int warehouse_ID, int orderline_ID) {

		StringBuffer sql = new StringBuffer("");

		BigDecimal qty = Env.ZERO;

		sql.append("select " + "	coalesce (sum(mi.movementqty),0) " + "from  " + "	m_inoutline mi  "
				+ "	join m_inout mi2 on(mi2.m_inout_id = mi.m_inout_id) " + "where  " + "	mi2.docstatus ='IP'  "
				+ "	and mi.c_orderline_ID  = " + orderline_ID + "");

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

	/*
	 * by ayesha@02Sept2024
	 */
	private void updateInvGrandTotal() {

		if (TotalproductRows1 != null) {
			TotalproductRows1.getChildren().clear();
		}
		if (TotalproductColRow1 != null) {
			TotalproductColRow1.getChildren().clear();
		}

		grpTotalPanel.getChildren().clear();
		grpTotalPanel.appendChild(TotalparameterPanel);
		TotalparameterPanel.setStyle("height:80%; width:99%;position:absolute; overflow:auto;");
		TotalparameterPanel.appendChild(TotalPanelLayout);

		TotalproductColRow1 = TotalproductRows1.newRow();
		TotalproductColRow1.setStyle("background-color: #F5FFFA");
		Label t = new Label(" ");

		if (m_language != 0
				&& (m_noteNo == 3 || m_noteNo == 4 || m_noteNo == 5 || m_noteNo == 7 || m_noteNo == 10 || m_noteNo == 12
						|| m_noteNo == 14 || m_noteNo == 18 || m_noteNo == 19 || m_noteNo == 20 || m_noteNo == 21)) {
			t = new Label("Total");
			t.setStyle("font-weight:bold");
			if (m_language == 1) {
				t = new Label("সর্বমোট");
				t.setStyle("font-weight:bold;font-size:15px");
			}
			TotalproductColRow1.appendCellChild(t.rightAlign(), 9);
			t = new Label("" + linetotalAmount);
			TotalproductColRow1.appendCellChild(t.rightAlign(), 2);
			t.setStyle("font-weight:bold");
			t = new Label("" + linetotalSDAmount);
			TotalproductColRow1.appendCellChild(t.rightAlign(), 2);
			t.setStyle("font-weight:bold");
			t = new Label("" + linetotalVATAmount);
			TotalproductColRow1.appendCellChild(t.rightAlign(), 2);
			t.setStyle("font-weight:bold");
			t = new Label("");
			TotalproductColRow1.appendCellChild(t.rightAlign(), 3);

		} else if (m_language != 0) {
			t = new Label("Total");
			t.setStyle("font-weight:bold");
			if (m_language == 1) {
				t = new Label("সর্বমোট");
				t.setStyle("font-weight:bold;font-size:15px");
			}
			TotalproductColRow1.appendCellChild(t.rightAlign(), 19);
			t = new Label("" + linetotalAmount);
			TotalproductColRow1.appendCellChild(t.rightAlign(), 2);
			t.setStyle("font-weight:bold");
			t = new Label("" + linetotalAmount);
			TotalproductColRow1.appendCellChild(t.rightAlign(), 2);
			t.setStyle("font-weight:bold");
			t = new Label("" + linetotalSDAmount);
			TotalproductColRow1.appendCellChild(t.rightAlign(), 2);
			t.setStyle("font-weight:bold");
			t = new Label("" + linetotalVATAmount);
			TotalproductColRow1.appendCellChild(t.rightAlign(), 2);
			t.setStyle("font-weight:bold");
			t = new Label("" + linetotalATAmount);
			TotalproductColRow1.appendCellChild(t.rightAlign(), 2);
			t.setStyle("font-weight:bold");
			t = new Label("");
			TotalproductColRow1.appendCellChild(t.rightAlign(), 3);
		} else {
			t = new Label("Total");
			TotalproductColRow1.appendCellChild(t.rightAlign(), 14);
			t.setStyle("font-weight:bold");
			t = new Label("" + linetotalAmount);
			TotalproductColRow1.appendCellChild(t.rightAlign(), 2);
			t.setStyle("font-weight:bold");
			TotalproductColRow1.appendCellChild(new Label(), 2);
			t = new Label("" + linetotalVATAmount);
			TotalproductColRow1.appendCellChild(t.rightAlign(), 2);
			t.setStyle("font-weight:bold");
			t = new Label("" + linetotalSDAmount);
			TotalproductColRow1.appendCellChild(t.rightAlign(), 2);
			t.setStyle("font-weight:bold");

			if (m_noteNo >= 10 && m_noteNo <= 23) {
				t = new Label("");
				TotalproductColRow1.appendCellChild(t.rightAlign(), 2);
				t.setStyle("font-weight:bold");
			}
		}
	}

	BigDecimal dbvatfromproduct = Env.ZERO;

	private void getTaxRatefromOrdert(int tax_ID) {

		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append("select coalesce(tx.rate,0) from   C_Tax tx  where tx.C_Tax_ID =" + tax_ID);

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				dbvatfromproduct = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}
	}
	// end

	private KeyNamePair[] getITCPeriod() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + "SELECT C_Period_ID,name  FROM  C_Period  " + " WHERE AD_Client_ID=" + AD_Client_ID
				+ " and startdate::date between" + "	 date_trunc('month', '" + pr.getStartDate()
				+ "'::date-interval '" + noMonths + " months')::date " + " and (date_trunc('month', '"
				+ pr.getStartDate() + "'::date) + interval '5 months - 1 day')::date "
				+ " order by c_year_id,periodno asc";

		return DB.getKeyNamePairs(sql, true);
	}

	public Vector getamountList() {
		return amountData;
	}

}
