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
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;

import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MActivity;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MBPartner;
import org.compiere.model.MBank;
import org.compiere.model.MBankAccount;
import org.compiere.model.MClient;
import org.compiere.model.MDiscountSchemaBreak;
import org.compiere.model.MDocType;
import org.compiere.model.MElementValue;
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMailText;
import org.compiere.model.MRequisition;
import org.compiere.model.MRequisitionLine;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPayment;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MUOM;
import org.compiere.process.ProcessInfo;
///import org.compiere.report.ReportStarter;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.sysnova.model.MRequisitionLineExt;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.adempiere.webui.apps.AEnv;

/*
 * by ayesha
 */
public class WReqLineViewEdit extends Window implements EventListener, ValueChangeListener {

	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WReqLineViewEdit.class);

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

	private Groupbox grptotalPanel = new Groupbox();
	Panel parameterPanel = new Panel();
	Panel summaryListPanel = new Panel();
	Panel totalPanel = new Panel();

	// =====Schedule Info========
	private Label orgLabel = new Label();
	private WEditor orgField;

	private Label soLabel = new Label("Requisition No");
	private Label soField = new Label();

	private Label grandTotalLabel = new Label("Total");
	private Label grandTotalField = new Label();

	private Label trxOrgLabel = new Label("Trx Org");
	private Listbox trxOrgField = new Listbox();

	private Label activityLabel = new Label("Activity");
	private Listbox activityField = new Listbox();

	private Label soDateLabel = new Label("Requisition Date");
	private WDateEditor soDateField = new WDateEditor();

	private Label bpartnerLabel = new Label("Business Partner");
	private WSearchEditor bpartnerField = null;

	int C_Bank_Account_ID = 0;
	int C_Activity_ID = 0;
	int AD_TrxOrg_ID = 0;
	int C_Invoice_ID = 0;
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
	int M_Requisition_ID = 0;
	private int m_WindowNo;
	ArrayList prevlineMap = new ArrayList();

	// ==================================
	private ArrayList shipQtyList = new ArrayList();

	private ArrayList productLblList = new ArrayList();
	/////////////////////////////////////////////////////////////

	public WReqLineViewEdit() {
	}

	public WReqLineViewEdit(int window_no, int req_ID, ArrayList lMap) {
		m_WindowNo = window_no;
		M_Requisition_ID = req_ID;
		prevlineMap = lMap;
		// invoiceList=invList;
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
	ArrayList billInv_List = null;

	protected void initForm() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			confirmPanel.addActionListener(Events.ON_CLICK, this);

			int StatusID = getStatusID();

			createMainPanel();
			createSelectionPanel();
			addOrderLine();
			billInv_List = getOrderLine();
			for (int i = 0; i < billInv_List.size(); i++) {
				int bill_MR_ID = (Integer) billInv_List.get(i);
				addOrderLineDetail(i + 1, bill_MR_ID);

			}
			addtotalpanel();

			// confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init

	private ArrayList getOrderLine() {
		ArrayList data1 = new ArrayList();

		String sql = "Select M_RequisitionLine_ID from M_RequisitionLine where M_Requisition_ID= " + M_Requisition_ID
				+ " and isActive='Y'  " + " order by line";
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

		MRequisition req = new MRequisition(Env.getCtx(), M_Requisition_ID, null);

		row1.appendCellChild(soLabel, 1);
		row1.appendCellChild(soField, 3);
		soField.setValue(req.getDocumentNo());

		row1.appendCellChild(soDateLabel, 1);
		row1.appendCellChild(soDateField.getComponent(), 3);
		soDateField.setValue(req.getDateDoc());
		soDateField.setReadWrite(false);

		row1.appendCellChild(grandTotalLabel, 1);
		row1.appendCellChild(grandTotalField, 3);
		grandTotalField.setValue("" + req.getTotalLines().setScale(2, BigDecimal.ROUND_HALF_UP));

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");
		Label t = new Label("Please click on product to view each product's Last 10 PO data");
		row1.appendCellChild(t, 12);
		t.setStyle("font-weight:bold;color: #D70040 ;font-size:15px; text-align:center");

		confirmPanel.setEnabled("Ok", true);

	} // createSelectionPanel

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		this.getChildren().clear();

		m_selectionList.clear();
		shipQtyList.clear();
		// grpSelectionPanel.setStyle("width:98%;position:absolute; top:0%;
		// overflow:auto");
		this.appendChild(grpSelectionPanel);
		this.setTooltiptext("www.sysnova.com");

		Caption c1 = new Caption("Requisition");
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("background-color:#F5FFFA");

		Caption title2 = new Caption("Requisition Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel
				.setStyle("height:70%; width:99%;left:0%;position:absolute; overflow:auto;background-color:#F5FFFA");
		this.appendChild(grptotalPanel);

		grpTotal.setStyle("height:8%;overflow:auto;position:absolute;width:99%;top:84%;");
		this.appendChild(grpTotal);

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

		grptotalPanel.getChildren().clear();
		m_selectionList.clear();
		invList.clear();
		invIDList.clear();
		hm.clear();
		shipQtyList.clear();
		totalAmt = Env.ZERO;

		productLblList.clear();

		Caption title2 = new Caption("Requisition Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:80%; width:98%;position:absolute; overflow:auto;");
		summaryListPanel.appendChild(grptotalPanelLayout);

		productColRow = productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t = new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		// productColRow.appendChild(t);

		t = new Label("Line No");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 1);

		t = new Label("Product Code");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 1);

		t = new Label("Product Name");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 3);

		t = new Label("UOM");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 1);

		t = new Label("Available Qty");
		t.setStyle("font-weight:bold;color:blue");
		// productColRow.appendCellChild(t,1);

		t = new Label("Specification");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 1);
		t.setStyle("font-weight:bold;color:blue");

		t = new Label("Segment");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 1);
		t.setStyle("font-weight:bold;color:blue");

		t = new Label("Department");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 1);
		t.setStyle("font-weight:bold;color:blue");

		t = new Label("Date Required");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 1);
		t.setStyle("font-weight:bold;color:blue");

		t = new Label("Qty");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 1);
		t.setStyle("font-weight:bold;color:blue");

		t = new Label("Rate");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 1);
		t.setStyle("font-weight:bold;color:blue");

		t = new Label("Amount");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 1);
		t.setStyle("font-weight:bold;color:blue");

	}

	private void addOrderLineDetail(int sl, int M_reqLine_ID) {
		productColRow = productRows.newRow();
		if (sl % 2 == 0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");
		cb = new Checkbox();
		cb.setSelected(true);
		cb.setEnabled(false);
		cb.addActionListener(this);
		// m_selectionList.add(cb);
		// productColRow.appendChild(cb);

		Vector line = new Vector();

		MRequisitionLineExt rl = new MRequisitionLineExt(Env.getCtx(), M_reqLine_ID, null);
		MProduct mp = new MProduct(Env.getCtx(), rl.getM_Product_ID(), null);

		String aa = "";

		aa = String.valueOf(rl.getLine());
		Label lineLabel = new Label(aa);
		productColRow.appendCellChild(lineLabel, 1);
		// lineLabel.addEventListener(Events.ON_CLICK, this);
		// lineLabel.setStyle("cursor: pointer; text-decoration:
		// underline;font-weight:bold;color:blue");

		// aa=String.valueOf(mp.getValue()+"-"+mp.getName());
		// productColRow.appendChild(new Label(aa));

		aa = String.valueOf(mp.getValue());
		productColRow.appendCellChild(new Label(aa), 1);

		aa = String.valueOf(mp.getName());
		Label t = new Label(aa);
		productColRow.appendCellChild(t, 3);
		t.addEventListener(Events.ON_CLICK, this);
		t.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color:blue");
		productLblList.add(t);

		MUOM uom = new MUOM(Env.getCtx(), rl.getC_UOM_ID(), null);
		aa = String.valueOf(uom.getUOMSymbol());
		t = new Label(aa);
		t.setStyle("text-align: center");
		productColRow.appendCellChild(t, 1);

		BigDecimal avlQty = getavailableQty(rl.getM_Product_ID(), 0);
		aa = "" + avlQty.setScale(2, BigDecimal.ROUND_FLOOR);
		// productColRow.appendCellChild(new Label(aa).rightAlign(),1);

		if (rl.getDescription() != null) {
			t = new Label("" + rl.getDescription());
			productColRow.appendCellChild(t, 1);
		} else {
			t = new Label("");
			productColRow.appendCellChild(t, 1);
		}

		if (rl.getC_Activity_ID() > 0) {
			MActivity seg = new MActivity(Env.getCtx(), rl.getC_Activity_ID(), null);
			t = new Label("" + seg.getName());
			productColRow.appendCellChild(t, 1);
		} else {
			t = new Label("");
			productColRow.appendCellChild(t, 1);
		}

		if (rl.getUser1_ID() > 0) {
			MElementValue funct = new MElementValue(Env.getCtx(), rl.getUser1_ID(), null);
			t = new Label("" + funct.getName());
			productColRow.appendCellChild(t, 1);
		} else {
			t = new Label("");
			productColRow.appendCellChild(t, 1);
		}

		if (rl.getDateRequired() != null) {
			DateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
			String text = dateFormat.format(rl.getDateRequired());
			t = new Label("" + text);
			productColRow.appendCellChild(t, 1);
		} else {
			t = new Label("");
			productColRow.appendCellChild(t, 1);
		}

		aa = "" + rl.getQty();
		productColRow.appendCellChild(new Label(aa).rightAlign(), 1);

		aa = "" + df.format(rl.getPriceActual());
		productColRow.appendCellChild(new Label(aa).rightAlign(), 1);

		BigDecimal amount = rl.getPriceActual().multiply(rl.getQty());
		aa = "" + df.format(amount);
		productColRow.appendCellChild(new Label(aa).rightAlign(), 1);

		totalAmt = totalAmt.add(amount);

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

			for (int i = 0; i < billInv_List.size(); i++) {
				Label ordrLabel = (Label) productLblList.get(i);

				if (source == ordrLabel) {
					int M_reqLine_ID = (Integer) billInv_List.get(i);
					MRequisitionLineExt rl = new MRequisitionLineExt(Env.getCtx(), M_reqLine_ID, null);
					MProduct mp = new MProduct(Env.getCtx(), rl.getM_Product_ID(), null);

					if (mp.get_ID() > 0) {
						WLastPOHistory ss = new WLastPOHistory(m_WindowNo, mp.get_ID());
						ss.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {
							@Override
							public void onEvent(Event event) throws Exception {
								if(ss.isDispose()) {
									dispose();
								}
							}
						});
					}
				}
			}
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
		BigDecimal totalQty = Env.ZERO;
		MRequisition ordr = new MRequisition(Env.getCtx(), M_Requisition_ID, null);

		dataList.clear();
		// hm=prevlineMap;

		for (int i = 0; i < invList.size(); i++) {
			Vector line = (Vector) invList.get(i);
			int C_OrderLine_ID = (Integer) line.get(0);
			WNumberEditor toBeShippedQty = (WNumberEditor) line.get(1);
			BigDecimal qty = (BigDecimal) toBeShippedQty.getValue();
			MOrderLine ol = new MOrderLine(Env.getCtx(), C_OrderLine_ID, null);
			BigDecimal toBeShipQty = ol.getQtyOrdered().subtract(ol.getQtyDelivered());
			MProduct mp = new MProduct(Env.getCtx(), ol.getM_Product_ID(), null);
			BigDecimal avlQty = getavailableQty(ol.getM_Product_ID(), ordr.getM_Warehouse_ID());
			if (qty.compareTo(toBeShipQty) > 0) {
				FDialog.error(m_WindowNo, this, "FillMandatory",
						"Entered qty is greater than to be shipped qty for line : " + ol.getLine());
				return;
			}
			if (qty.compareTo(avlQty) > 0) {
				FDialog.error(m_WindowNo, this, "FillMandatory",
						"Entered qty is greater than available qty for line : " + ol.getLine());
				return;
			}
			totalQty = totalQty.add(qty);
			if (qty.compareTo(Env.ZERO) > 0) {
				// if(hm.containsKey(M_Requisition_ID)){
				// ArrayList list1=(ArrayList)hm.get(M_Requisition_ID);
				if (prevlineMap != null && prevlineMap.size() > 0) {
					for (int j = 0; j < prevlineMap.size(); j++) { // && (!mp.getName().toLowerCase().equals("oxygen
																	// bag")
						Vector line1 = (Vector) prevlineMap.get(j);
						int orderLine_ID = (Integer) line1.get(0);
						BigDecimal qty1 = (BigDecimal) line1.get(1);
						if (orderLine_ID == C_OrderLine_ID)
							line1.set(1, qty);
					}

				} else {
					Vector line1 = new Vector();
					line1.add(C_OrderLine_ID);
					line1.add(qty);
					line1.add(avlQty);
					dataList.add(line1);
				}
			}

		}

		// if(dataList != null && dataList.size() > 0)
		// hm.put(M_Requisition_ID,dataList);

		dispose();

	}

	private BigDecimal getavailableQty(int m_pro_ID, int warehouse_ID) {

		StringBuffer sql = new StringBuffer("");

		warehouse_ID = Env.getContextAsInt(Env.getCtx(), "#M_WareHouse_ID");

		BigDecimal qty = Env.ZERO;

		sql.append("SELECT coalesce(sum(s.qtyonhand) ,0) AS QtyAvailable FROM M_Storage s, M_Locator ml "
				+ " WHERE s.M_Product_ID =" + m_pro_ID + " AND s.m_locator_id=ml.M_Locator_ID "
				+ " AND ml.M_Warehouse_ID = " + warehouse_ID + "");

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

	public ArrayList getList() {
		return dataList; // lineMap;
	}

	private Groupbox grpTotal = new Groupbox();
	Panel TotalListPanel = new Panel();

	Grid TotalLayout = new Grid();
	Rows TotalRows = TotalLayout.newRows();
	Row TotalRow = null;
	BigDecimal totalAmt = Env.ZERO;
	BigDecimal totalCrAmt = Env.ZERO;
	BigDecimal totalDrAmt = Env.ZERO;
	BigDecimal tamtl = Env.ZERO;
	BigDecimal vatamtl = Env.ZERO;
	BigDecimal tvatamtl = Env.ZERO;

	private Label TotalLabel = new Label("Total");
	private Label TotalField = new Label();
	private Label TotalvatField = new Label();
	private Label TotaltvatField = new Label();
	private Label TotalDrField = new Label();
	private Label TotalCrField = new Label();
	// ===============================================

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
		TotalLabel.setStyle("font-weight: bold");
		TotalRow.appendCellChild(TotalLabel.rightAlign(), 13);
		// TotalRow.appendCellChild(TotalDrField.rightAlign(), 2);
		/// TotalRow.appendCellChild(TotalCrField.rightAlign(), 2);
		TotalRow.appendCellChild(TotalField.rightAlign(), 1);
		// TotalRow.appendCellChild(TotalvatField.rightAlign(), 1);
		// TotalRow.appendCellChild(TotaltvatField.rightAlign(), 1);
		TotalField.setStyle("font-weight: bold");
		TotalvatField.setStyle("font-weight:bold;");
		TotaltvatField.setStyle("font-weight:bold;");

		TotalField.setValue("" + df.format(totalAmt));
	}
}
