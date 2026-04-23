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
import org.compiere.model.MOrder;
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
public class WLastPOHistory extends Window implements EventListener, ValueChangeListener {

	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WLastPOHistory.class);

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

	private Label soLabel = new Label("Product");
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
	int M_Product_ID = 0;
	private int m_WindowNo;
	ArrayList prevlineMap = new ArrayList();

	// ==================================
	private ArrayList shipQtyList = new ArrayList();
	private ArrayList poLblList = new ArrayList();
	/////////////////////////////////////////////////////////////

	public WLastPOHistory() {
	}

	public WLastPOHistory(int window_no, int product_ID) {
		m_WindowNo = window_no;
		M_Product_ID = product_ID;
		initForm();
		this.setHeight("90%");
		this.setWidth("70%");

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
			billInv_List = getOrderData();
			for (int i = 0; i < billInv_List.size(); i++) {
				Vector line = (Vector) billInv_List.get(i);
				addOrderLineDetail(i + 1, line);
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init

	private ArrayList getOrderData() {
		ArrayList data1 = new ArrayList();

		String sql = "Select to_char(co.dateordered,'YYYY-MM-dd') ,co.DocumentNo "
				+ " ,(select cb.name from C_bpartner cb where cb.C_bpartner_ID = co.C_bpartner_ID ) supplier"
				+ "  , coalesce(round(cl.qtyordered,2),0),  coalesce(round(cl.priceEntered,2),0)"
				+ ", co.C_order_ID   "
				+ "	from C_order co join C_orderline cl on (co.C_order_ID = cl.C_order_ID )"
				+ "  where cl.M_product_ID = " + M_Product_ID + " and cl.isActive='Y'  "
				+ " and co.docstatus in ('CO','CL') "
				/*
				+ " and  co.c_order_ID in (select  co2.c_order_ID from c_order co2 where co2.c_order_ID = co.c_order_ID   and exists "
				+ "					(select 1 from C_orderline cl2 where cl2.c_order_ID = co2.c_order_ID and cl2.isActive='Y'  and cl.C_orderline_ID = cl2.C_orderline_ID "
				+ "					 and cl2.M_product_ID = " + M_Product_ID + " ) "
				+ "		and co2.docstatus in ('CO','CL') order by co2.DocumentNo desc fetch first 10 row only 	" + " )"
				*/
				+ " order by co.DocumentNo desc fetch first 10 row only   " + "  ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getString(1));
				line.add(rs.getString(2));
				line.add(rs.getString(3));
				line.add(rs.getString(4));
				String rate = df.format(rs.getBigDecimal(5));
				line.add(rate);
				line.add(rs.getInt(6));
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

		MProduct prod = new MProduct(Env.getCtx(), M_Product_ID, null);

		row1.appendCellChild(soLabel,1);
		row1.appendCellChild(soField,6);
		soField.setValue( prod.getValue()+"_"+prod.getName());
		soField.setStyle("font-weight:bold;color: #D70040 ;font-size:15px; text-align:center");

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

		Caption c1 = new Caption("Product");
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("background-color:#F5FFFA");

		Caption title2 = new Caption("PO Data");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel
				.setStyle("height:70%; width:99%;left:0%;position:absolute; overflow:auto;background-color:#F5FFFA");
		this.appendChild(grptotalPanel);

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
		
		poLblList.clear();

		Caption title2 = new Caption("PO Data");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:80%; width:98%;position:absolute; overflow:auto;");
		summaryListPanel.appendChild(grptotalPanelLayout);

		productColRow = productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t = new Label("Sl");
		t.setStyle("font-weight:bold;color:blue");
		// productColRow.appendChild(t);

		t = new Label("Sl");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 1);

		t = new Label("PO Date");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 2);

		t = new Label("PO Number");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 2);

		t = new Label("Supplier Name");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 3);

		t = new Label("PO Qty");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 2);

		t = new Label("PO Rate");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 2);
		t.setStyle("font-weight:bold;color:blue");

	}

	private void addOrderLineDetail(int sl, Vector line) {
		String poDate = "" + line.get(0);
		String pono = "" + line.get(1);
		String supplier = "" + line.get(2);
		String poqty = "" + line.get(3);
		String porate = "" + line.get(4);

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

		String aa = "";

		aa = "" + (sl);
		Label t = new Label(aa);
		productColRow.appendCellChild(t, 1);
		t.setStyle("text-align: center");

		aa = "" + poDate;
		t = new Label(aa);
		productColRow.appendCellChild(t, 2);
		t.setStyle("text-align: center");

		aa = "" + pono;
		t = new Label(aa);
		productColRow.appendCellChild(t, 2);
		t.addEventListener(Events.ON_CLICK, this);
		t.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color:blue");
		poLblList.add(t);

		aa = "" + supplier;
		t = new Label(aa);
		productColRow.appendCellChild(t, 3);

		aa = "" + poqty;
		t = new Label(aa);
		productColRow.appendCellChild(t, 2);
		t.setStyle("text-align: right");

		aa = "" +  porate ;
		t = new Label(aa);
		productColRow.appendCellChild(t, 2);
		t.setStyle("text-align: right");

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
				Label ordrLabel = (Label) poLblList.get(i);

				if (source == ordrLabel) {
					Vector line = (Vector) billInv_List.get(i);
					int po_ID = (Integer) line.get(5);
					AEnv.zoom(MOrder.Table_ID, po_ID);
					isDispose = true;
					dispose();
				}
			}
		}else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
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
		boolean OK = false;
		confirmPanel.setEnabled("Ok", true);
	}

	/**
	 * Enable/disable qty based on selection
	 * 
	 * @param source JCheckBox or JRadioButton
	 */

	ArrayList dataList = new ArrayList();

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
	
	boolean isDispose = false;
	public boolean isDispose() {
		return isDispose;
	}
}
