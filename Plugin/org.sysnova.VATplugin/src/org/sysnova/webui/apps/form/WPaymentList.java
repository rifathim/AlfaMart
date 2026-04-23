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
import org.sysnova.model.MPaymentInovice;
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

public class WPaymentList extends Window implements EventListener, ValueChangeListener {

	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WPaymentList.class);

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

	BigDecimal totalAmount = Env.ZERO;
	BigDecimal totalSDAmount = Env.ZERO;
	BigDecimal totalVATAmount = Env.ZERO;

	BigDecimal linetotalAmount = Env.ZERO;
	BigDecimal lineVDSAmount = Env.ZERO;
	BigDecimal linetotalSDAmount = Env.ZERO;
	BigDecimal linetotalVATAmount = Env.ZERO;

	private Label totalAmountField = new Label();
	private Label totalSDAmountField = new Label();
	private Label totalVATAmountField = new Label();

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

	private int m_language = 0;
	String m_banglaNote = "";
	String m_banglaLbl = "";

	public WPaymentList() {
	}

	public WPaymentList(int window_no, int noteNo, String lbl, int C_Period_ID, int AD_Org_ID, ArrayList lMap,
			int language, String banglaNote, String banglaLbl) {
		m_WindowNo = window_no;
		m_noteNo = noteNo;
		prevlineMap = lMap;
		m_lbl = lbl;
		m_C_Period_ID = C_Period_ID;
		m_AD_Org_ID = AD_Org_ID;
		m_language = language;
		m_banglaNote = banglaNote;
		m_banglaLbl = banglaLbl;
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

		String sql = "Select  coalesce(sum( ci.payamt ),0) payamt, count(ci.t_paymentinovice_ID ) "
				+ " from t_paymentinovice ci  " + " where ci.noteno= " + m_noteNo + " and ci.isActive='Y' "
				+ " and  ci.docstatus in ('CO','CL') " + " and ci.dateAcct::date between  '" + pr.getStartDate()
				+ "'::date " + " and '" + pr.getEndDate() + "'::date  "
				/*
				 * + " and cil.ITCDate::date between" + "	 date_trunc('month', '" +
				 * pr.getStartDate() + "'::date-interval '" + noMonths + " months')::date " +
				 * " and '" + pr.getEndDate() + "'::date  "
				 */
				+ " ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				totalAmount = rs.getBigDecimal(1);
				// totalVATAmount = rs.getBigDecimal(2);
				// totalSDAmount = rs.getBigDecimal(3);
				PayCount = rs.getInt(2);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		// update data
		totalAmountField.setValue("" + totalAmount);
		// totalVATAmountField.setValue(""+totalVATAmount);
		// totalSDAmountField.setValue(""+totalSDAmount);
		// end

	}

	private void viewInvData() {
		addOrderLine();
		billInv_List.clear();
		linetotalAmount = Env.ZERO;
		linetotalSDAmount = Env.ZERO;
		linetotalVATAmount = Env.ZERO;
		lineVDSAmount = Env.ZERO;
		billInv_List = getInvoiceLine();
		for (int i = 0; i < billInv_List.size(); i++) {
			// int bill_MR_ID = (Integer) billInv_List.get(i);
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

		String sql = " select \n"
				+ "	ROW_NUMBER() OVER ( ORDER BY t_paymentinovice_id ) sl\n"
				+ "	,taxid,bpname,address,totallines,vdsamt,billchallan,billchallandate::date,vdspayno,vdspaydate::date,acc_code,coalesce(description	,'') description \n "
				+ ", t_paymentinovice_id \n"
				+ "from\n"
				+ "(Select \n"
				+ "	ci.t_paymentinovice_ID ,coalesce(ci.payamt,0) payamt  \n"
				+ "	,  vdsl.c_invoice_ID , coalesce(vdsl.payamt,0) vdsAmt\n"
				+ "	,ci.documentno vdsPayNo ,ci.dateacct::date vdsPayDate\n"
				+ ",(case when ci.T_AccountCode_id is not null and  ci.T_CircleOffice_id is not null\n"
				+ "			then '1/1133/'||(select tt.value from T_CircleOffice tt where tt.T_CircleOffice_id= ci.T_CircleOffice_id limit 1)||'/'||\n"
				+ "			(select tt.value from T_AccountCode tt where tt.T_AccountCode_id= ci.T_AccountCode_id limit 1)\n"
				+ "			when ci.T_AccountCode_id is not null and  ci.T_CircleOffice_id is null\n"
				+ "			then '1/1133/'||(select tt.value from T_AccountCode tt where tt.T_AccountCode_id= ci.T_AccountCode_id limit 1)\n"
				+ "			when ci.T_AccountCode_id is null and  ci.T_CircleOffice_id is not null\n"
				+ "			then '1/1133/'||(select tt.value from T_CircleOffice tt where tt.T_CircleOffice_id= ci.T_CircleOffice_id limit 1)\n"
				+ "			else '' end) acc_code\n"
				+ "	,ci.description\n"
				+ "from \n"
				+ "	t_paymentinovice ci   \n"
				+ "	join T_VDSLine vdsl on ( vdsl.T_VDS_ID =  ci.T_VDS_ID ) \n"
				+ "where\n"
				+ "	ci.noteno= "+m_noteNo+" and ci.isActive='Y'  and  ci.docstatus in ('CO','CL')  \n"
				+ " and ci.dateAcct::date between '" + pr.getStartDate() + "'::date " + " and '" + pr.getEndDate()+ "'::date  "
				+ "	and ci.AD_Org_ID = "+m_AD_Org_ID+" \n"
				+ ")vdsData\n"
				+ "join (\n"
				+ "	select \n"
				+ "		ci.c_bpartner_id,coalesce(ci.billno,ci.ChallanNo) billChallan,coalesce(ci.ChallanDate::date ,ci.dateinvoiced::date ) billChallanDate\n"
				+ "		,ci.c_invoice_ID, coalesce(ci.totallines,0) totallines\n"
				+ "	from c_invoice ci \n"
				+ ")invData on (vdsData.c_invoice_ID = invData.c_invoice_ID)\n"
				+ "join (\n"
				+ "	select \n"
				+ "		cb.c_bpartner_id, cb.taxID , cb.name bpName\n"
				+ "		, (\n"
				+ "			select (case WHEN (addr is not null and addr != '') and cname is not null then  addr||', '||cname\n"
				+ "		              WHEN (addr is not null and addr != '') and cname is null then  addr\n"
				+ "		      WHEN (addr is null or addr = '') and cname is not null then  cname\n"
				+ "		      else '' end )\n"
				+ "		  from\n"
				+ "		  (\n"
				+ "		  select\n"
				+ "		      case\n"
				+ "		       when postal is not null\n"
				+ "		        then  TRIM(BOTH ', ' FROM\n"
				+ "		           COALESCE(address1 || ', ', '') || COALESCE(address2 || ', ', '') || COALESCE(address3 || ', ', '') ||\n"
				+ "		           COALESCE(address4 || ', ', '') || COALESCE(address5 || ', ', '') || COALESCE(city || ' -', '') || COALESCE(postal, '')\n"
				+ "		           )\n"
				+ "		    else  (TRIM(BOTH ', ' FROM\n"
				+ "		      COALESCE(address1 || ', ', '') || COALESCE(address2 || ', ', '') || COALESCE(address3 || ', ', '') || COALESCE(address4 || ', ', '') ||\n"
				+ "		      COALESCE(address5 || ', ', '') ||  COALESCE(city || ' ,', '') ))\n"
				+ "		    end   addr ,(SELECT ' '||name\n"
				+ "		         FROM c_country cc\n"
				+ "		         WHERE cc.c_country_ID = cl.c_country_ID limit 1) cname\n"
				+ "		  from  c_location cl where cl.c_location_ID \n"
				+ "		  		= (select cbl.c_location_id from c_bpartner_location cbl where cbl.c_bpartner_id =  cb.c_bpartner_id fetch first row only )\n"
				+ "		  )loc1 limit 1) as address\n"
				+ "	from c_bpartner cb \n"
				+ ")bp on (bp.c_bpartner_id = invData.c_bpartner_id )\n"
				+ "order by vdsPayDate ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
 				Vector line = new Vector();
				line.add(rs.getInt(1));
				line.add(rs.getString(2));
				line.add(rs.getString(3));
				line.add(rs.getString(4));
				line.add(rs.getBigDecimal(5));
				line.add(rs.getBigDecimal(6));
				line.add(rs.getString(7));
				line.add(rs.getString(8));
				line.add(rs.getString(9));
				line.add(rs.getString(10));
				line.add(rs.getString(11));
				line.add(rs.getString(12));
				line.add(rs.getInt(13));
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
		//row1.appendCellChild(bpartnerLabel, 1);
		//row1.appendCellChild(bpartnerField.getComponent(), 2);

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

		//row1.appendCellChild(createdQLabel, 1);
		Hbox hbox = new Hbox();
		hbox.appendChild(createdQFrom);
		hbox.appendChild(createdQTo);
		//row1.appendCellChild(hbox, 2);
		createdQFrom.addEventListener(Events.ON_CHANGE, this);
		createdQTo.addEventListener(Events.ON_CHANGE, this);

		//row1.appendCellChild(new Label("Total value"), 1);
		//row1.appendCellChild(totalAmountField, 2);

		// row1.appendCellChild(new Label("Total VAT"),1);
		// row1.appendCellChild(totalVATAmountField,2);

		// row1.appendCellChild(new Label("Total SD"),1);
		// row1.appendCellChild(totalSDAmountField,2);

		//row1.appendCellChild(new Label(""), 6);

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
		
		if(m_language != 0 && m_noteNo == 24) {
			
			t = new Label("SL No.");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("ক্রমিক নং");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 1);
	
			t = new Label("Supplier's BIN");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("সরবরাহকারীর বিআইএন নম্বর");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 2);
	
			t = new Label("Supplier's Name");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("সরবরাহকারীর নাম");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 2);
			
			t = new Label("Supplier's Address");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("সরবরাহকারীর ঠিকানা");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 2);
			
			t = new Label("Value");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("মূল্য");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 2);
			
			t = new Label("Deducted VAT");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("কর্তিত মূল্য সংযোজন কর");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 2);
			
			t = new Label("Invoice No(Challan/Bill No-etc.)");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("ইনভয়েস নং (চালানপত্র, বিল নম্বর ইত্যাদি)");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 2);
			
			t = new Label("Invoice/Challan/Bill Date");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("ইনভয়েস বিলের তারিখ");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 2);
			
			t = new Label("VAT Deduction at source,Certificate No ");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("কর্তিত মূল্য সংযোজন কর সনদপত্র নং");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 2);
			
			t = new Label("VAT Deduction at source,Certificate Date");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("কর্তিত মূল্য সংযোজন কর সনদপত্র তারিখ");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 2);
			
			t = new Label("Tax deposit Account Code");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("অ্যাকাউন্ট কােড কর পিরেশািধত");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 3);
			
			t = new Label("Notes");
			t.setStyle("font-weight:bold;color:blue");
			if (m_language == 1) {
				t = new Label("মন্তব্য");
				t.setStyle("font-weight:bold;color:blue;font-size:15px");
			}
			productColRow1.appendCellChild(t, 2);
			
			HeaderPanel.setStyle("height:80px;width:100%;");
			summaryListPanel.setStyle("height:78%; width:99%;position:absolute; overflow:auto;");
			
		}else if (m_language != 0){
			
		}else {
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
	
			t = new Label("Amount");
			t.setStyle("font-weight:bold;color:blue");
			productColRow1.appendCellChild(t, 2);
		}
	}

	int cnt = 0;

	private void addOrderLineDetail(int sl, Vector line) {

		productColRow = productRows.newRow();
		if (sl % 2 == 0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");
		
		String aa = "";
		Label t = new Label(aa);
		if(m_language != 0 && m_noteNo == 24) {
			int slNo = (Integer) line.get(0);
			String bpTax = ""+line.get(1);
			String bpName = ""+line.get(2);
			String address = ""+line.get(3);
			BigDecimal value = (BigDecimal) line.get(4);
			BigDecimal vdsAmt = (BigDecimal) line.get(5);
			String invNo = ""+line.get(6);
			String invdate = ""+line.get(7);
			String vdsNo = ""+line.get(8);
			String vdsDate = ""+line.get(9);
			String depoNo = ""+line.get(10);
			String desc = ""+line.get(11);
			
			aa = ""+slNo;
			t = new Label(aa);
			productColRow.appendCellChild(t, 1);
			
			aa = ""+bpTax;
			t = new Label(aa);
			productColRow.appendCellChild(t, 2);
			
			aa = ""+bpName;
			t = new Label(aa);
			productColRow.appendCellChild(t, 2);
			
			aa = ""+address;
			t = new Label(aa);
			productColRow.appendCellChild(t, 2);
			
			aa = ""+value;
			t = new Label(aa);
			productColRow.appendCellChild(t, 2);
			
			aa = ""+vdsAmt;
			t = new Label(aa);
			productColRow.appendCellChild(t, 2);
			
			aa = ""+invNo;
			t = new Label(aa);
			productColRow.appendCellChild(t, 2);
			
			aa = ""+invdate;
			t = new Label(aa);
			productColRow.appendCellChild(t, 2);
			
			aa = ""+vdsNo;
			t = new Label(aa);
			productColRow.appendCellChild(t, 2);
			
			aa = ""+vdsDate;
			t = new Label(aa);
			productColRow.appendCellChild(t, 2);
			
			aa = ""+depoNo;
			t = new Label(aa);
			productColRow.appendCellChild(t, 3);
			t.setTooltiptext(depoNo);
			
			aa = ""+desc;
			t = new Label(aa);
			productColRow.appendCellChild(t, 2);
			
			linetotalAmount = linetotalAmount.add(value);
			lineVDSAmount = lineVDSAmount.add(vdsAmt);
			
		}else if(m_language != 0 ) { 
		
		}else {
			int pay_ID = (Integer) line.get(12);
			// int existingPr_ID = (Integer) line.get(1);			
			cb = new Checkbox();
			cb.setSelected(true);
			cb.setEnabled(false);
			cb.addActionListener(this);

			// Vector line = new Vector();
			MPaymentInovice ol = new MPaymentInovice(Env.getCtx(), pay_ID, null);

			aa = "";
			if (ol.getMushakNo() != null)
				aa = "" + ol.getMushakNo();
			t = new Label(aa);
			productColRow.appendCellChild(t, 2);

			aa = "";
			aa = String.valueOf(formatter11.format(ol.getDateAcct()));
			t = new Label(aa);
			productColRow.appendCellChild(t, 2);

			aa = "";
			if (ol.getC_BPartner_ID() > 0) {
				aa = ol.getC_BPartner().getValue() + "_" + ol.getC_BPartner().getName();
			}
			t = new Label(aa);
			productColRow.appendCellChild(t, 2);

			aa = "" + df.format(ol.getPayAmt());
			productColRow.appendCellChild(new Label(aa).rightAlign(), 2);

			linetotalAmount = linetotalAmount.add(ol.getPayAmt());
			// linetotalSDAmount = linetotalSDAmount.add(ol.getSupplementaryDutyAmt());
			// linetotalVATAmount = linetotalVATAmount.add(ol.getTaxAmt());
		}
		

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
								totalAmount = totalAmount.subtract(ol.getLineNetAmt());
								totalSDAmount = totalSDAmount.subtract(ol.getSupplementaryDutyAmt());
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
		Label t = new Label("Total");
		
		t = new Label("Total");
		t.setStyle("font-weight:bold");
		if (m_language == 1) {
			t = new Label("সর্বমোট");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		TotalproductColRow1.appendCellChild(t.rightAlign(), 14);
		
		t = new Label("" + linetotalAmount);
		TotalproductColRow1.appendCellChild(t.rightAlign(), 2);
		t.setStyle("font-weight:bold");
		// TotalproductColRow1.appendCellChild(new Label(), 2);
		t = new Label("" + linetotalVATAmount);
		// TotalproductColRow1.appendCellChild(t.rightAlign(), 2);
		t.setStyle("font-weight:bold");
		t = new Label("" + linetotalSDAmount);
		// TotalproductColRow1.appendCellChild(t.rightAlign(), 2);
		t.setStyle("font-weight:bold");
		t = new Label("");
		// TotalproductColRow1.appendCellChild( t.rightAlign() , 2);
		t.setStyle("font-weight:bold");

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
