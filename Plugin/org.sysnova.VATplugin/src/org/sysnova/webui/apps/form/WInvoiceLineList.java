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
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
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
import org.adempiere.webui.event.ValueChangeEvent;

import org.adempiere.webui.window.Dialog;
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
import org.compiere.util.Trx;
import org.sysnova.model.MInvoiceLineExt;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.adempiere.webui.apps.AEnv;

public class WInvoiceLineList extends Window implements EventListener, ValueChangeListener {

	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WInvoiceLineList.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList invList = new ArrayList();
	private ArrayList invIDList = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

	private Groupbox grpSelectionPanel = new Groupbox();

	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName = "WBillPaymentAndAllocation";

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

	private Label soLabel = new Label("Invoice No");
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
	int C_Invoice_ID = 0;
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
	BigDecimal totalVDSAmount = Env.ZERO;
	BigDecimal totalVATAmount = Env.ZERO;
	
	public WInvoiceLineList() {
	}

	public WInvoiceLineList(int window_no, int inv_ID, ArrayList lMap) {
		m_WindowNo = window_no;
		C_Invoice_ID = inv_ID;
		prevlineMap = lMap;
		initForm();
		this.setHeight("90%");
		this.setWidth("90%");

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
			dynParameter();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
			createMainPanel();
			createSelectionPanel();
			addOrderLine();
			ArrayList billInv_List = getInvoiceLine();
			for (int i = 0; i < billInv_List.size(); i++) {
				int bill_MR_ID = (Integer) billInv_List.get(i);
				addOrderLineDetail(i + 1, bill_MR_ID);
			}
			updateInvGrandTotal();
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init

	private ArrayList getInvoiceLine() {
		ArrayList data1 = new ArrayList();

		String sql = "Select C_InvoiceLine_ID from C_InvoiceLine where C_Invoice_ID= " + C_Invoice_ID
				+ " and isActive='Y' "
				+ " order by line";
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

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();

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

		MInvoice inv = new MInvoice(Env.getCtx(), C_Invoice_ID, null);

		row1.appendCellChild(soLabel);
		row1.appendCellChild(soField);
		soField.setValue(inv.getDocumentNo());

		row1.appendCellChild(soDateLabel);
		row1.appendCellChild(soDateField.getComponent());
		soDateField.setValue(inv.getDateInvoiced());
		soDateField.setReadWrite(false);

		row1.appendCellChild(grandTotalLabel);
		row1.appendCellChild(grandTotalField);
		grandTotalField.setValue("" + inv.getGrandTotal().setScale(2, BigDecimal.ROUND_HALF_UP));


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
		grpdetailsPanel.setStyle("height:60%; width:99%;left:0%;position:absolute; overflow:auto;background-color:#F5FFFA");
		this.appendChild(grpdetailsPanel);
		
		grpTotalPanel.setStyle("height:15%; width:99%;top:75% ;left:0%;position:absolute; overflow:auto;background-color:#F5FFFA");
		this.appendChild(grpTotalPanel);

		confirmPanel.setStyle("height:30px; width:12.5%;top:90%; position:absolute; right:2%;overflow:auto");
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

		Caption title2 = new Caption("Invoice Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		// grpdetailsPanel.appendChild(title2);

		HeaderPanel.appendChild(entryPanelLayout);
		HeaderPanel.setStyle("height:50px;width:100%;");
		grpdetailsPanel.appendChild(HeaderPanel);

		grpdetailsPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:80%; width:99%;position:absolute; overflow:auto;");
		summaryListPanel.appendChild(grptotalPanelLayout);

		productColRow = productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		productColRow1 = productRows1.newRow();
		productColRow1.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t = new Label("Select");
		t.setStyle("font-weight:bold;color:blue");

		t = new Label("Line No");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 2);

		t = new Label("Product Code");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 2);

		t = new Label("Product Name");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 3);

		t = new Label("UOM");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 2);

		t = new Label("Rate");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,2);

		t = new Label("Order Qty");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 2);
		
		t = new Label("Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,2);
		
		t = new Label("VAT (%)/Tariff Rate");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,2);

		t = new Label("VAT Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 2);

		t = new Label("VDS Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,2);

	}

	private void addOrderLineDetail(int sl, int C_OrderLine_ID) {
		productColRow = productRows.newRow();
		if (sl % 2 == 0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");
		
		cb = new Checkbox();
		cb.setSelected(true);
		cb.setEnabled(false);
		cb.addActionListener(this);

		Vector line = new Vector();

		MInvoiceLineExt ol = new MInvoiceLineExt(Env.getCtx(), C_OrderLine_ID, null);
		MProduct mp = new MProduct(Env.getCtx(), ol.getM_Product_ID(), null);

		String aa = "";

		aa = String.valueOf(ol.getLine());
		Label lineLabel = new Label(aa);
		productColRow.appendCellChild(lineLabel, 2);

		aa = String.valueOf(mp.getValue());
		productColRow.appendCellChild(new Label(aa), 2);

		aa = String.valueOf(mp.getName());
		productColRow.appendCellChild(new Label(aa), 3);

		MUOM uom = new MUOM(Env.getCtx(), ol.getC_UOM_ID(), null);
		aa = String.valueOf(uom.getUOMSymbol());
		Label t = new Label(aa);
		t.setStyle("text-align: center");
		productColRow.appendCellChild(t, 2);
		
		aa = "" + df.format(ol.getPriceEntered());
		productColRow.appendCellChild(new Label(aa).rightAlign(), 2);

		aa = "" + ol.getQtyEntered();
		productColRow.appendCellChild(new Label(aa).rightAlign(), 2);
	
		aa = "" + ol.getLineNetAmt();
		productColRow.appendCellChild(new Label(aa).rightAlign(), 2);
		
		aa = "" + ol.getValueAddedTax();
		productColRow.appendCellChild(new Label(aa).rightAlign(), 2);
		
		aa = "" + ol.getTaxAmt();
		productColRow.appendCellChild(new Label(aa).rightAlign(), 2);
		
		aa = "" + ol.getVDSAmt();
		productColRow.appendCellChild(new Label(aa).rightAlign(), 2);
		
		totalAmount = totalAmount.add(ol.getLineNetAmt());
		totalVDSAmount  = totalVDSAmount.add(ol.getVDSAmt());
		totalVATAmount = totalVATAmount.add(ol.getTaxAmt());
	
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
			dispose();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			dispose();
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
		Object source = e.getSource();
		MInvoice ordr = new MInvoice(Env.getCtx(), C_Invoice_ID, null);

		if (name.equals("toBeShippedQty")) {

		}
		if (((String) name).equals("AD_Org_ID")) {
			if (value != "") {
				AD_Org_ID = Integer.parseInt(("" + value));
			} else {
				AD_Org_ID = 0;
			}
		} else if (name.equals("C_BPartner_ID")) {
			if (value != null) {
				bpartnerField.setValue(value);
				m_C_BPartner_ID = ((Integer) value).intValue();
			}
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
		TotalproductColRow1.appendCellChild(t.rightAlign(), 13);
		t.setStyle("font-weight:bold");
		  t = new Label(""+totalAmount);
		TotalproductColRow1.appendCellChild( t.rightAlign() , 2);
		t.setStyle("font-weight:bold");
		TotalproductColRow1.appendCellChild(new Label(), 2);
		t = new Label(""+totalVATAmount);
		TotalproductColRow1.appendCellChild( t.rightAlign() , 2);
		t.setStyle("font-weight:bold");
		t = new Label(""+totalVDSAmount);
		TotalproductColRow1.appendCellChild( t.rightAlign() , 2);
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
}
