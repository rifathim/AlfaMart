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

/**
 * 
 * @work- This form to return of a shipment
 * 
 * @author Shusmita
 * 
 * @Sysnova Information Systems Limited
 * 
 * @version v 1.0   Mar 25 , 2018
*/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.util.Callback;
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
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridWindow;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MCharge;
import org.compiere.model.MDiscountSchema;
import org.compiere.model.MDiscountSchemaBreak;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLocation;
import org.compiere.model.MLocator;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRMA;
import org.compiere.model.MRMALine;
import org.compiere.model.MRole;
import org.compiere.model.MUOM;
import org.compiere.model.MUser;
import org.compiere.model.MWarehouse;
import org.compiere.print.ReportCtl;
import org.compiere.print.ReportEngine;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.model.MRMALineExt;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

public class WPurchaseReturn extends CustomViewFormFactory
		implements IFormController, EventListener, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	public ADForm getForm() {
		return form;
	}

	private Textbox descriptn = new Textbox();
	/** Product to create BOMs from */
	private MProduct m_product;
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WPurchaseReturn.class);
	/** List of all selectors */
	private ArrayList m_deleteList = new ArrayList();

	/** List of all quantities */
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();

	/** List of all products */
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();

	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();

	private Label orgLabel = new Label();
	private WEditor orgField;
	private Label locatorLabel = new Label();
	private Label wareHouseLabel = new Label();
	private Label bpartnerLabel = new Label();

	private Label Desc = new Label();

	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	Panel allProductPanel = new Panel();
	private Label pic = new Label("Powered By: ");
	private int AD_Org_ID = 0;

	/** Other parameters */
	Trx trx = null;

	Properties ctx = Env.getCtx();
	String trxName = Trx.createTrxName("WRMAToReturn"); // 18 Nov 09
	MAttributeInstance mAttributeInstance = null;
	int M_AttributeSetInstance_ID = 0;
	/** List of all m_attributesetInsList */

	GridField m_gridField = null;

	private int M_Locator_ID = 0;
	private int M_Warehouse_ID = 0;
	/** Line Counter */
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/** List of Availavle Qty quantities */
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	/** List of Sales quantities */
	private ArrayList<Textbox> m_SalesQtyList = new ArrayList<Textbox>();
	private ArrayList<Textbox> shipmentQtyList = new ArrayList<Textbox>();

	private ArrayList<Textbox> enterQtyList = new ArrayList<Textbox>();
	private ArrayList<Textbox> stripQtyList = new ArrayList<Textbox>();

	private String info = "";

	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();
	private WSearchEditor bpartnerSearch = null;
	private WSearchEditor mInOutSearch = null;
	private Listbox mInOutField = new Listbox();

	ArrayList productList = new ArrayList();
	ArrayList rma_productList = new ArrayList();

	ArrayList gross_productList = new ArrayList();

	private Textbox bpartnerSearchField = new Textbox();

	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();

	Row productRow = null;
	Row productColRow = null;
	Row summaryRow = null;

	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouse_id = 0;

	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();

	private Label invoiceLabel = new Label("Invoice");
	// private WSearchEditor invoiceField = null;
	private Textbox invoiceField = new Textbox();

	private Label typeLabel = new Label("Gross Return");
	private Checkbox typeField = new Checkbox();

	private Label prodLabel = new Label("Product");
	private Textbox prodField = new Textbox();

	private Label prodPriceLabel = new Label("Trade Price");
	private Label prodPriceField = new Label();

	private Label prodQtyLabel = new Label("Product Qty");
	private WNumberEditor prodQtyField = new WNumberEditor();

	private Label prodStripQtyLabel = new Label("Product Strip Qty");
	private WNumberEditor prodStripQtyField = new WNumberEditor();

	private Label salesRepLabel = new Label("Sales Rep");
	// private WSearchEditor salesRepField=null;
	private Textbox salesRepField = new Textbox();

	private Checkbox allSelectField = new Checkbox();

	int statusID = 0;
	boolean isSave = false;
	int AD_Client_ID = 0;
	int orgID = 0;
	boolean isEntered = false;
	private String description;
	HashMap m_discountMap = new HashMap();

	int old_productCategory_ID = 0;
	int m_C_BPartner_ID = 0;
	int m_M_Product_ID = 0;
	int ship_C_Order_ID = 0;
	int m_C_Order_ID = 0;
	int rmaIdGlobal = 0;

//////////////////
	private Label RSLabel = new Label();
	int M_RMAType_ID = 0;
	int m_Invoice_ID = 0;
	int m_product_id = 0;
	int AD_User_ID = 0;

	int type_id = 0;

	private Label invDateLabel = new Label("Invoice Date");
	private Label invDateField = new Label();

	// ================Added by Shusmita on 2019-11-20
	private Label costCenterLabel = new Label("Cost Center");
	private Listbox costCenterField = new Listbox();
	int costCenter_ID = 0;

	private Label priceListLabel = new Label("Price List");
	private Listbox priceListField = new Listbox();

	/////////////////////////////////////////////////////////////

	public WPurchaseReturn() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			int StatusID = getStatusID();
			AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
			/*
			 * if (AD_Client_ID != 1000001) {// 1000000){ String sms =
			 * "You are not authorize to use this return window. Contact with administrator/www.sysnova.com"
			 * ; FDialog.error(m_WindowNo, form, "Publisher Warrenty", sms); return; }
			 */
			if (StatusID == 0) {
				String sms = "Login with * Organization";
				FDialog.warn(m_WindowNo, sms, "Error");
				return;

			} else {
				createSelectionPanel();
			}
			// Center
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init

	/**
	 * Dispose
	 */
	public void dispose() {

	} // dispose

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		// BPartner
		int AD_Column_ID = 2893; // C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);

		// MInOut
		AD_Column_ID = 3521; // M_inout_id
		MLookup lookupMInOut = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		mInOutSearch = new WSearchEditor("M_InOut_ID", true, false, true, lookupMInOut);
		mInOutSearch.addValueChangeListener(this);

		prodQtyField = new WNumberEditor("productQty", false, false, true, DisplayType.Quantity, "");
		prodQtyField.addValueChangeListener(this);

		prodStripQtyField = new WNumberEditor("prodStripQtyField", false, false, true, DisplayType.Quantity, "");
		prodStripQtyField.addValueChangeListener(this);

		// Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		// 17 June 09
		int status_id = 0;
		for (int i = 0; i < orgL.getSize(); i++) {
			Object obj = orgL.getElementAt(i);
			if (obj instanceof KeyNamePair) {
				KeyNamePair lookupKNPair = (KeyNamePair) obj;
				int y = lookupKNPair.getKey();
				if (orgL.getSize() == 2 && y != -1) {
					AD_Org_ID = lookupKNPair.getKey();
				}
			}
		}

		// if(AD_Org_ID!=0)
		if (AD_Org_ID > 0) {
			KeyNamePair[] keyNamePair = getWareHouses("" + AD_Org_ID);
			if (keyNamePair != null && keyNamePair.length == 2) {
				status_id = 2;
			} else {
				status_id = 1;
			}
		} else {
			status_id = 0;
		}
		setStatusID(status_id);
		setOrgID(AD_Org_ID);
	} // dynParameter

	private Grid productgrid = new Grid();
	private Label SN = new Label();
	private Label PVALUE = new Label();
	private Label PNAME = new Label();
	private Label UOM = new Label();
	private Label UPRO = new Label();
	private Label UPROEntered = new Label();
	private Label AVLQTY = new Label();
	private Label ODRQTY = new Label();
	private Label SHPQTY = new Label();
	private Label SHPNOW = new Label();
	private Label TOT = new Label();
	private Label pname = new Label();
	private Label CNL = new Label();
	private Label alreadyReturnedQty = new Label();
	// private Label packSize = new Label("Pack Size");
	private Label packSize = new Label("Attribute");
	private Label qtyLabel = new Label("Qty");
	private Label stripLabel = new Label("Strip Qty");

	private void shipMentPanel() {

		SN.setValue("Line No");
		SN.setStyle("font-weight: bold");
		PVALUE.setValue("Code");
		PVALUE.setStyle("font-weight: bold");
		PNAME.setValue("Product Name");
		PNAME.setStyle("font-weight: bold");
		UOM.setValue("UOM");
		UOM.setStyle("font-weight: bold");
		ODRQTY.setValue("Received(GRN) Qty");
		ODRQTY.setStyle("font-weight: bold");
		alreadyReturnedQty.setValue("Returned Qty");
		alreadyReturnedQty.setStyle("font-weight: bold");
		SHPNOW.setValue("Return Qty");
		SHPNOW.setStyle("font-weight: bold");
		CNL.setValue("Select");
		topRow = prows.newRow();
		topRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		// topRow.appendChild(CNL);
		topRow.appendChild(allSelectField);
		// allSelectField.setDisabled(true);
		// allSelectField.setSelected(true);
		allSelectField.addActionListener(this);

		topRow.appendChild(SN);
		topRow.appendChild(PVALUE);
		// PVALUE.setStyle("font-weight:bold;color:blue");
		topRow.appendCellChild(PNAME,3);
		// PNAME.setStyle("font-weight:bold;color:blue");
		//topRow.appendChild(packSize);
		packSize.setStyle("font-weight: bold");
		// packSize.setStyle("font-weight:bold;color:blue");

		topRow.appendChild(UOM);
		// UOM.setStyle("font-weight:bold;color:blue");

		topRow.appendChild(ODRQTY);
		Label availableQty = new Label("Stock Qty");
		availableQty.setStyle("font-weight: bold");
		topRow.appendChild(availableQty);
		// ODRQTY.setStyle("font-weight:bold;color:blue");
		topRow.appendChild(alreadyReturnedQty);
		topRow.appendChild(SHPNOW);
	}

	private void shipmentproductDisplay(int sl, Vector productLine) {
		topRow = prows.newRow();
		if (sl % 2 == 0)
			topRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			topRow.setStyle("border-width:0.1px;background: #F5F5F5");

		Checkbox cb = new Checkbox();
		cb.setImage("/images/Ok16.png");
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_deleteList.add(cb);
		topRow.appendChild(cb);
		String aa = "";
		boolean selected = true;

		int prodId = (Integer) productLine.get(0);
		MProduct mp = new MProduct(Env.getCtx(), prodId, null);

		aa = String.valueOf((Integer) productLine.get(8));
		topRow.appendChild(new Label(String.valueOf(aa))); // rcount

		aa = (String) productLine.get(1);
		topRow.appendChild(new Label(aa));

		aa = String.valueOf(productLine.get(2));
		topRow.appendCellChild(new Label(aa),3);

		/*
		 * if(mp.getSKU() != null && !mp.getSKU().equals("null")) {
		 * aa=String.valueOf(mp.getSKU()); topRow.appendChild(new Label(aa)); }else {
		 * aa=""; topRow.appendChild(new Label(aa)); }
		 */
		aa = String.valueOf(productLine.get(9));
		//topRow.appendChild(new Label(aa));

		aa = String.valueOf(productLine.get(3));
		topRow.appendChild(new Label(aa));

		aa = String.valueOf(((BigDecimal) productLine.get(4)).setScale(2, BigDecimal.ROUND_UP));
		;
		topRow.appendChild(new Label(aa));

		int inout_line = (Integer) productLine.get(6);
		MInOutLine InoutLine = new MInOutLine(Env.getCtx(), inout_line, null);

		BigDecimal avlQty = getQtyOnHand(prodId, M_Locator_ID, InoutLine.getM_AttributeSetInstance_ID(), null);
		topRow.appendChild(new Label("" + avlQty.setScale(2, BigDecimal.ROUND_UP)));

		BigDecimal returnedQty = getAlreadyReturnedQty(inout_line);
		topRow.appendChild(new Label("" + returnedQty));

		/*
		 * Textbox salesEnterQty = new Textbox(); salesEnterQty.setValue("0");
		 * salesEnterQty.setWidth("70px"); salesEnterQty.setEnabled(false);
		 * salesEnterQty.addEventListener(Events.ON_OK, this);
		 * salesEnterQty.addEventListener(Events.ON_CHANGE, this);
		 * topRow.appendChild(salesEnterQty); enterQtyList.add(salesEnterQty);
		 * 
		 * Textbox salesStripQty = new Textbox(); salesStripQty.setValue("0");
		 * salesStripQty.setWidth("70px"); salesStripQty.setEnabled(false);
		 * topRow.appendChild(salesStripQty);
		 * salesStripQty.addEventListener(Events.ON_OK, this);
		 * salesStripQty.addEventListener(Events.ON_CHANGE, this);
		 * stripQtyList.add(salesStripQty);
		 */

		Textbox salesQty = new Textbox();
		salesQty.setValue("0");
		salesQty.setWidth("70px");
		salesQty.setEnabled(false);
		topRow.appendChild(salesQty);
		shipmentQtyList.add(salesQty);
	}

	// ============================For Gross Return=======================

	private void shipMentPanel1() {

		SN.setValue("Serial No");
		PVALUE.setValue("Code");
		PVALUE.setStyle("font-weight:bold");
		PNAME.setValue("Product Name");
		UOM.setValue("UOM");
		ODRQTY.setValue("Shipment Qty");
		alreadyReturnedQty.setValue("Already Returned Qty");
		SHPNOW.setValue("Return Qty");
		CNL.setValue("Select");

		topRow = prows.newRow();

		topRow.appendCellChild(SN, 1);
		// SN.setStyle("font-weight:bold;color:blue");

		topRow.appendCellChild(allSelectField, 1);
		allSelectField.setImage("/images/Ok16.png");
		allSelectField.addActionListener(this);

		// CNL.setStyle("font-weight:bold;color:blue");

		topRow.appendCellChild(PVALUE, 1);
		// PVALUE.setStyle("font-weight:bold;color:blue");
		topRow.appendCellChild(PNAME, 3);
		// PNAME.setStyle("font-weight:bold;color:blue");
		topRow.appendCellChild(UOM, 1);
		// UOM.setStyle("font-weight:bold;color:blue");
		topRow.appendCellChild(packSize, 1);
		// packSize.setStyle("font-weight:bold;color:blue");
		// topRow.appendChild(ODRQTY);
		// ODRQTY.setStyle(" ");
		// topRow.appendChild(alreadyReturnedQty);
		// alreadyReturnedQty.setStyle(" ");
		topRow.appendCellChild(qtyLabel, 1);
		// qtyLabel.setStyle("font-weight:bold;color:blue");
		topRow.appendCellChild(stripLabel, 1);
		// stripLabel.setStyle("font-weight:bold;color:blue");
		topRow.appendCellChild(SHPNOW, 1);
		// SHPNOW.setStyle("font-weight:bold;color:blue");

	}

	int count_prod = 0;

	private void shipmentproductDisplay1(BigDecimal Qty) {

		topRow = prows.newRow();
		count_prod = count_prod + 1;
		topRow.appendCellChild(new Label("" + count_prod), 1);

		Checkbox cb = new Checkbox();
		cb.setImage("/images/Ok16.png");
		cb.setSelected(true);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_deleteList.add(cb);
		topRow.appendCellChild(cb, 1);
		String aa = "";
		boolean selected = true;

		MProduct mp = new MProduct(Env.getCtx(), m_product_id, null);
		MUOM um = new MUOM(Env.getCtx(), mp.getC_UOM_ID(), null);
		gross_productList.add(m_product_id);

		aa = mp.getValue();
		topRow.appendCellChild(new Label(aa), 1);

		aa = mp.getName();
		topRow.appendCellChild(new Label(aa), 3);

		aa = um.getUOMSymbol();
		topRow.appendCellChild(new Label(aa), 1);

		aa = String.valueOf(mp.getSKU());
		topRow.appendCellChild(new Label(aa), 1);

		Textbox salesEnterQty = new Textbox();
		salesEnterQty.setValue("0");
		salesEnterQty.setWidth("70px");
		// salesEnterQty.setEnabled(false);
		salesEnterQty.addEventListener(Events.ON_OK, this);
		salesEnterQty.addEventListener(Events.ON_CHANGE, this);
		topRow.appendCellChild(salesEnterQty, 1);
		enterQtyList.add(salesEnterQty);

		Textbox salesStripQty = new Textbox();
		salesStripQty.setValue("0");
		salesStripQty.setWidth("70px");
		// salesStripQty.setEnabled(false);
		topRow.appendCellChild(salesStripQty, 1);
		salesStripQty.addEventListener(Events.ON_OK, this);
		salesStripQty.addEventListener(Events.ON_CHANGE, this);
		stripQtyList.add(salesStripQty);

		Textbox salesQty = new Textbox();
		salesQty.setValue("" + Qty);
		salesQty.setWidth("70px");
		// salesQty.setEnabled(false); //false by shyamal
		topRow.appendCellChild(salesQty, 1);
		shipmentQtyList.add(salesQty);
	}

	// ==================+++End

	public BigDecimal getAlreadyReturnedQty(int inoutLine_id) {

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		BigDecimal returnedQty = Env.ZERO;

		sql = new StringBuffer("");
		sql.append(" SELECT SUM(Qty) FROM M_RMALine rl " + " JOIN M_RMA r ON (r.M_RMA_ID = rl.M_RMA_ID) "
				+ " WHERE M_InOutLine_ID = " + inoutLine_id + " AND r.Processed = 'Y' AND r.DocStatus IN ('CO')");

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

	private void findRma(String trxName) {

		// m_SalesQtyList.clear();
		// shipmentQtyList.clear();
		// productList.clear();
		// prod.clear();
		data.clear();
		rma_productList.clear();
		Allproducttot = Env.ZERO;
		rma_productList = getProductFroRma(trxName);

	}

	public ArrayList getProductFroRma(String trxName) {
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
		sql.append(
				"SELECT rml.M_INOUTLINE_ID,rml.M_RMAline_ID,qty from M_RMAline rml " + "where M_RMA_ID=" + rmaIdGlobal);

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

	private int findShipment(int ship_C_Order_ID, BigDecimal Qty) {

		// createMainPanel();
		m_SalesQtyList.clear();
		grpSelectProd.getChildren().clear();
		if (prows != null)
			prows.getChildren().clear();
		if (topRow != null)
			topRow.getChildren().clear();
		allProductPanel.getChildren().clear();
		grpSelectProd.appendChild(allProductPanel);
		allProductPanel.appendChild(productgrid);
		allProductPanel.setStyle("height:90%; width:98%;  position:absolute;  overflow:auto");
		m_deleteList.clear();
		shipmentQtyList.clear();
		enterQtyList.clear();
		stripQtyList.clear();
		count_prod = 0;
		Allproducttot = Env.ZERO;
		data.clear();
		productList.clear();
		gross_productList.clear();
		// rcount=0;

		if (ship_C_Order_ID > 0) {
			shipMentPanel();
			productList = getProductFroShipment();
			boolean conf = false;
			for (int i = 0; i < productList.size(); i++) {
				conf = true;
				Vector productLine = (Vector) productList.get(i);
				rcount = (i + 1);
				System.out.println(productLine);
				shipmentproductDisplay(i + 1, productLine);

			}
			if (conf == false) {

				FDialog.error(m_WindowNo, form, "Error", "Order Line found For this Document Number");
				// bpartnerSearch.setValue(null);
				bpartnerSearchField.setValue(null);

			}
		} else {
			if (typeField.isSelected()) {
				shipMentPanel1();
				shipmentproductDisplay1(Qty);

			}
		}
		return 1;
	}

	public ArrayList getProductFroShipment() {

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
		sql.append(
				" SELECT cl.M_Product_ID,p.value as pvalue,p.name as pnqame,um.name as uom, cl.movementqty as alreadyShipqty, "
						+ " io.issotrx,cl.m_inoutline_id,cl.c_orderline_id,cl.line"
						+ ",(select description from m_attributesetinstance where m_attributesetinstance_id=cl.m_attributesetinstance_id) as packsie "
						+ ", cl.M_locator_ID,io.m_warehouse_ID " // 11,12
						+ " from m_inoutline cl " + " INNER JOIN M_Product p ON (cl.M_Product_ID=p.M_Product_ID) "
						+ " INNER JOIN c_uom um ON (um.c_uom_ID=p.c_uom_ID) "
						+ " INNER JOIN m_inout io ON (io.m_inout_ID=cl.m_inout_ID) "
						+ " Inner Join C_OrderLine ol on (ol.C_OrderLine_ID=cl.C_OrderLine_ID)"
						+ " where  cl.m_InOut_ID = " + ship_C_Order_ID + "  and ol.line < 9000000"
						+ " order by cl.line,pvalue");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();

				line.add(rs.getInt(1));
				line.add(rs.getString(2));
				line.add(rs.getString(3));
				line.add(rs.getString(4));
				line.add(rs.getBigDecimal(5));
				line.add(rs.getString(6));
				line.add(rs.getInt(7));
				line.add(rs.getInt(8));
				line.add(rs.getInt(9));
				line.add(rs.getString(10));
				//
				M_Warehouse_ID = rs.getInt(12);
				M_Locator_ID = rs.getInt(11);
				//
				System.out.println("Shipment Product----------------------" + line);
				data.add(line);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		//
		if (M_Warehouse_ID > 0) {
			MWarehouse warehouse = MWarehouse.get(Env.getCtx(), M_Warehouse_ID);
			wareHouseField.setValue(warehouse.getName());
			
			KeyNamePair[] locatorKeyNamePair = getLocators("" + M_Warehouse_ID);
			locatorField.removeAllItems();
			for (int i = 0; i < locatorKeyNamePair.length; i++) {
				locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);	
				if(M_Locator_ID  == locatorKeyNamePair[i].getKey()) {
					locatorField.setSelectedIndex(i);
				}
			}
		}
		//
		
		return data;
	}

	Rows prows = productgrid.newRows();
	Row topRow = null;
	private int rcount = 1;

	/*
	 * productEntryPanel For entry product name
	 * 
	 */
	/**************************************************************************
	 * Create Selection Panel
	 */
	private void createSelectionPanel() {
		orgLabel.setValue("Organization");
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue("Warehouse");
		// bpartnerLabel.setValue("Customer");
		bpartnerLabel.setValue("Vendor");

		RSLabel.setValue("GRN No"); // RSLabel.setValue("Shipment No");
		dateLabel.setText("Date");

		String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		row1.appendCellChild(orgLabel, 2);
		row1.appendCellChild(orgField.getComponent(), 4);
		row1.setVisible(true);
		orgLabel.setStyle("font-weight:bold");
		//
		typeField.addActionListener(this);
		typeLabel.setStyle("font-weight:bold");

		invoiceField.addEventListener(Events.ON_OK, this);
		invoiceField.addEventListener(Events.ON_CHANGE, this);
		invoiceLabel.setStyle("font-weight:bold");
		invoiceField.setWidth("150px");

		// MR NO
		RSLabel.setStyle("font-weight:bold;color: #FB2C36");
		row1.appendCellChild(RSLabel, 2);
		mInOutField.setRows(1);
		mInOutField.setMold("select");
		
		row1.appendCellChild(mInOutField, 3);
		mInOutField.setWidth("150px");
		mInOutField.addActionListener(this);
		// Date
		row1.appendCellChild(dateLabel, 2);
		row1.appendCellChild(dateField.getComponent(), 3);
		dateLabel.setStyle("font-weight:bold;color: #FB2C36");

		// Vendor
		bpartnerSearchField.setWidth("280px");
		row1.appendCellChild(bpartnerLabel, 2);
		row1.appendCellChild(bpartnerSearchField, 5);
		/// bpartnerSearchField.addEventListener(Events.ON_OK, this);
		/// bpartnerSearchField.addEventListener(Events.ON_CHANGE, this);
		bpartnerSearchField.setEnabled(false);
		bpartnerLabel.setStyle("font-weight:bold");

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

 		int wareHouseId = 0;
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		KeyNamePair[] warehouseFieldKeyNamePair = getWareHouses("" + AD_Org_ID);

		for (int i = 0; i < warehouseFieldKeyNamePair.length; i++) {
			wareHouseField.appendItem(warehouseFieldKeyNamePair[i].getName(), warehouseFieldKeyNamePair[i]);
			if (warehouseFieldKeyNamePair != null) {
				wareHouseId = warehouseFieldKeyNamePair[i].getKey();
				wareHouseField.setSelectedIndex(i);
				M_Warehouse_ID = warehouseFieldKeyNamePair[i].getKey();
			}
			
		}
//		if (warehouseFieldKeyNamePair != null && warehouseFieldKeyNamePair.length ==2)
//		{
//			wareHouseField.setSelectedIndex(1);			
//			M_Warehouse_ID = wareHouseId;
//		}
		row1.appendCellChild(wareHouseLabel, 2);
		row1.appendCellChild(wareHouseField, 4);
		wareHouseField.setWidth("200px");
		wareHouseField.addActionListener(this);
		wareHouseLabel.setStyle("font-weight:bold;color: #FB2C36");
		//
		KeyNamePair[] mInOutFieldKeyNamePair = getShipment();
		for (int i = 0; i < mInOutFieldKeyNamePair.length; i++) {
			mInOutField.appendItem(mInOutFieldKeyNamePair[i].getName(), mInOutFieldKeyNamePair[i]);

		}
		// Locator
		KeyNamePair[] locatorKeyNamePair = getLocators("" + wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
			if (locatorKeyNamePair != null && locatorKeyNamePair.length == 2) {
//				if (locatorKeyNamePair[i].getKey() != -1 && M_Locator_ID <= 0) {
//					M_Locator_ID = locatorKeyNamePair[i].getKey();
//				}
				if(i==1) {
					locatorField.setSelectedIndex(i);
					M_Locator_ID=locatorKeyNamePair[i].getKey();
				}
			}

		}
//		if (locatorKeyNamePair != null && locatorKeyNamePair.length == 2) {
//			locatorField.setSelectedIndex(1);
//		}

		// locatorField.setEnabled(false);
		row1.appendCellChild(locatorLabel, 2);
		row1.appendCellChild(locatorField, 3);
		locatorField.setWidth("150px");
		locatorField.addEventListener(Events.ON_SELECT, this);
		locatorLabel.setStyle("font-weight:bold;color: #FB2C36");

		// description
		Desc.setValue("Description");
		/// row1.appendCellChild(Desc.rightAlign());
		row1.appendCellChild(Desc, 2);
		row1.appendCellChild(descriptn, 10);
		descriptn.setStyle("width:570px;height:40px");
		descriptn.setMultiline(true);
		Desc.setStyle("font-weight:bold"); // grpSelectionPanel.appendChild(selectionPanel);

		// mainLayout
		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", true);
		getPriceLists(AD_Org_ID);
		M_PriceList_Version();
	} // createSelectionPanel

	// ================Added by Shusmita on 2019-11-20================
	private KeyNamePair[] getCostCenter() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "Select 	C_ElementValue_ID,ev.value||'-'||ev.name" + " from 	C_Element e"
				+ " join C_ElementValue ev on (e.C_Element_ID = ev.C_Element_ID)" + " where e.ad_client_id="
				+ AD_Client_ID + " and e.name like 'Cost Center' and e.isActive='Y' and ev.isActive='Y' "
				+ " and isSummary='N'  and isdoccontrolled='N' " // and (value like '3%') and (value like '11%' or value
																	// like '21%')
				+ " order by ev.value ";

		return DB.getKeyNamePairs(sql, true);
	}

	// ================Added by Shusmita on 2019-11-20================
	private KeyNamePair[] getPriceList(int org_ID) {

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "select M_PriceList_ID,name from  M_PriceList " + " where isSoPricelist='Y' and isActive='Y' "
				+ " and ad_client_id=" + AD_Client_ID + " and ad_org_ID=" + org_ID;

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getShipment() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " SELECT DISTINCT io.M_InOut_ID, io.DocumentNo FROM C_Invoice i"
				+ " JOIN C_Order o ON i.C_Order_ID = o.C_Order_ID"
				+ " JOIN M_InOut io ON io.C_Order_ID = o.C_Order_ID"
				+ " JOIN M_InOutLine iol ON io.M_InOut_ID = iol.M_InOut_ID"
				+ " LEFT JOIN (SELECT rl.M_InOutLine_ID, SUM(rl.Qty) AS RMA_Qty FROM M_RMALine rl"
				+ " JOIN M_RMA r ON r.M_RMA_ID = rl.M_RMA_ID WHERE r.Processed = 'Y' AND r.DocStatus = 'CO'"
				+ " GROUP BY rl.M_InOutLine_ID) rma ON rma.M_InOutLine_ID = iol.M_InOutLine_ID"
				+ " WHERE i.AD_Client_ID = "+AD_Client_ID
				+ " And io.m_warehouse_ID="+M_Warehouse_ID
				+ " AND io.DocStatus IN ('CO','CL') AND o.IsSoTrx = 'N' AND iol.MovementQty > COALESCE(rma.RMA_Qty, 0) ORDER BY io.DocumentNo;"
				+ "";
				
				
				/*" Select distinct io.M_InOut_ID,io.documentno " + " From C_Invoice i "
				+ " join C_Order o on (i.C_Order_ID=o.C_Order_ID) "
				+ " join M_InOut io on (io.C_Order_ID=o.C_Order_ID) " + " where i.ad_client_id=" + AD_Client_ID
				+ " AND io.docstatus in ('CO','CL') " + " and o.IsSoTrx='N' "
				// + " AND i.c_invoice_id="+m_Invoice_ID
				+ " order by io.documentno ";*/

		return DB.getKeyNamePairs(sql, true);
	}

	/**
	 * Get Array of getWareHouses
	 * 
	 * @return wareHouses
	 */
//	private KeyNamePair[] getWareHouses(String orgId) {
//		MOrg org = new MOrg(Env.getCtx(), Integer.valueOf(orgId + "").intValue(), null);
//		String sql = "" + "SELECT M_Warehouse_ID,name  FROM  M_Warehouse WHERE  AD_Org_ID=" + orgId
//				+ " and Name='"+org.getName()
//				+ "' and isintransit ='N' " + "  ORDER BY name";// 17 June 09
//		// System.out.println("sql"+sql);
//		return DB.getKeyNamePairs(
//				MRole.getDefault().addAccessSQL(sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
//	} // getWareHouses
	private KeyNamePair[] getWareHouses(String orgId) {
		MOrg org = new MOrg(Env.getCtx(), Integer.valueOf(orgId + "").intValue(), null);
		String sql = "" + "SELECT M_Warehouse_ID,Name  FROM  M_Warehouse  " + "WHERE  isActive='Y' and AD_Org_ID="
				+ orgId + " and Name='"+org.getName()
						+ "' and isintransit ='N' " + " ORDER BY Name";// 17 June 09
		//// //System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
//	private KeyNamePair[] getLocators(String wareHouseId) {
//		MWarehouse wh = new MWarehouse(Env.getCtx(), Integer.valueOf(wareHouseId + "").intValue(), null);
//		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator  "
//				+ "WHERE  Value='"+wh.getName()
//				+ "' and lower(value) not like '%replacement%' and isActive='Y' and M_Warehouse_ID=" + wareHouseId
//				+ " ORDER BY Value";
//		; // 17 June 09
//
//		// System.out.println("sql"+sql);
//		return DB.getKeyNamePairs(
//				MRole.getDefault().addAccessSQL(sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
//	} // getWareHouses
	
	private KeyNamePair[] getLocators(String wareHouseId) {
		MWarehouse wh = new MWarehouse(Env.getCtx(), Integer.valueOf(wareHouseId + "").intValue(), null);
		MOrg org = new MOrg(Env.getCtx(), wh.getAD_Org_ID(), null);
				
		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator  " + "WHERE Value='L-"+org.getValue()//L-AZ01
				+ "' AND  M_Warehouse_ID=" + wareHouseId
				+ " ORDER BY Value"; // 17 June 09

		// //System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	// getWareHouses

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */
	private Groupbox pictur = new Groupbox();
	private Label sysnova = new Label("sysnova");

	private void createMainPanel() {

		log.config(": " + m_product);
		form.getChildren().clear();

		m_deleteList.clear();//
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		m_attributesetInsFromList.clear();
		m_SalesQtyList.clear();

		grpSelectionPanel.setStyle("width:100%; left:0%; top:0%; overflow:auto");// background:#ccffff;
		form.appendChild(grpSelectionPanel);
		// form.setTooltiptext("www.sysnova.com");

		grpSelectProd.setStyle("height:60%; width:100%;  position:absolute;  overflow:auto");
		form.appendChild(grpSelectProd);

		pictur.setStyle(
				"height:5%; width:25%;top:90.5%; position:absolute; background: #ccffff;left:2.5%; overflow:auto");
		pic.setStyle(" width:100%; position:absolute;top:20%;font-size: 12px");
		pictur.appendChild(pic);

		sysnova.setStyle(" width:100%; position:absolute;top:10%; left:43%;  font-size: 18px");
		pictur.appendChild(sysnova);

		// confirmPanel.setStyle("height:20%; width:12.5%;position:absolute; left:0%;
		// top:92.5%; overflow:auto");
		confirmPanel.setStyle("height:30px; width:12.5%; top:92%; position:absolute; right:2%;overflow:auto");

		form.appendChild(confirmPanel);
		// this.setBorder("normal");

		Grid parameterLayout1 = new Grid(); // GridFactory.newGridLayout();
		parameterPanel.setVisible(true);
		parameterLayout1.setHeight("100%");
		parameterLayout1.setHeight("100%");
		// confirmPanel.appendChild(parameterLayout1);
		parameterLayout1.setVisible(true);
		Rows rows = parameterLayout1.newRows();
		Row row1 = rows.newRow();
		// Caption title = new Caption("Products In Location");
		grpSelectProd.getChildren().clear();
		// grpSelectProd.appendChild(title);
		Object orgFieldValue = orgField.getValue();
		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0 && M_Locator_ID > 0) {
				// addProductLines(m_product, m_qty);
				confirmPanel.setEnabled("Ok", true);
			} else {
				confirmPanel.setEnabled("Ok", true);
			}
		} else {
			confirmPanel.setEnabled("Ok", true);
		}
	} // createMainPanel

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		Object orgFieldValue = orgField.getValue();
		if (orgFieldValue != null) {
			AD_Org_ID = Integer.valueOf(orgFieldValue + "").intValue();
			setOrgID(AD_Org_ID);
		}
		if (source == wareHouseField) {
			Object warehouseFieldvalue = null;
			ListItem listitem = wareHouseField.getSelectedItem();
			KeyNamePair warehouseFieldKeyNamePair = null;
			// int M_Warehouse_ID=0;
			// String locatorName_from="";
			if (listitem != null) {
				warehouseFieldKeyNamePair = (KeyNamePair) listitem.getValue();
				warehouseFieldvalue = warehouseFieldKeyNamePair.getKey();
				// locatorName_from=warehouseFieldKeyNamePair.getName();
			}
			if (warehouseFieldvalue != null) {
				M_Warehouse_ID = Integer.valueOf(warehouseFieldvalue + "").intValue();
			}

			KeyNamePair[] locatorKeyNamePair = getLocators("" + M_Warehouse_ID);
			locatorField.setRows(1);
			locatorField.setMold("select");
			locatorField.setName("selectionLicator");
			locatorField.removeAllItems();
			M_Locator_ID = 0;
			for (int i = 0; i < locatorKeyNamePair.length; i++) {

				locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
				// 22 March 10
//				if (locatorKeyNamePair != null && locatorKeyNamePair.length == 2) {
//					if (locatorKeyNamePair[i].getKey() != -1 && M_Locator_ID <= 0) {
//						M_Locator_ID = locatorKeyNamePair[i].getKey();
//					}
//				}
				if(i==1) {
					locatorField.setSelectedIndex(i);
					M_Locator_ID=locatorKeyNamePair[i].getKey();
				}

			}
//			if (locatorKeyNamePair != null && locatorKeyNamePair.length == 2) {
//				locatorField.setSelectedIndex(1);
//			}
		}

		if (source == locatorField) {
			Object locatorFieldvalue = null;
			ListItem listitem = locatorField.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair = null;
			M_Locator_ID = 0;
			String locatorName_from = "";
			if (listitem != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitem.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				locatorName_from = locatorFieldKeyNamePair.getName();
			}
			if (locatorFieldvalue != null) {
				M_Locator_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
			}
		}

		// Toggle Qty Enabled
		else if (source instanceof Checkbox) {
			confirmPanel.setEnabled("Ok", true);
			cmd_selectionShipment(source);
		} // JCheckBox or JRadioButton
		else if (source == invoiceField) {

			String invNo = (String) invoiceField.getValue();

			if (invNo != null) {
				StringBuffer sql = new StringBuffer("");
				int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
				String sqlExt1 = "";

				sql = new StringBuffer("");
				sql.append("select C_Invoice_ID from C_Invoice " + " Where AD_Client_ID= " + AD_Client_ID
						+ " AND  lower(documentno) ='" + invNo.toLowerCase() + "'");

				log.fine("InvSQL=" + sql.toString());
				Boolean conf = false;
				try {
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
					ResultSet rs = pstmt.executeQuery();
					if (rs.next()) {
						m_Invoice_ID = rs.getInt(1);
					}
					rs.close();
					pstmt.close();
				} catch (SQLException ex) {
					log.log(Level.SEVERE, sql.toString(), ex);
				}

				mInOutField.removeAllItems();
				ship_C_Order_ID = 0;
				if (m_Invoice_ID <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "Entered Invoice not found. Invoice No : " + invNo);
					invoiceField.setValue(null);
					return;
				}
				MInvoice inv = new MInvoice(Env.getCtx(), m_Invoice_ID, null);

				/*
				 * if(inv.getAD_Org_ID() != AD_Org_ID) { FDialog.error(m_WindowNo, form,
				 * "Error", "Invoice organization doesn't match with Login organization.");;
				 * invoiceField.setValue(null); return; }
				 */

				if (!inv.getDocStatus().equals("CO") || !inv.getDocStatus().equals("CO")) {
					FDialog.error(m_WindowNo, form, "Error", "Entered Invoice is not completed or closed.");
					invoiceField.setValue(null);
					return;
				}

				KeyNamePair[] keyNamePair = getShipment();
				int aa = keyNamePair.length;
				if (keyNamePair.length <= 1) {
					FDialog.error(m_WindowNo, form, "Error", "No Shipment found For this Invoice Number");
					invoiceField.setValue(null);
					return;
				}
				mInOutField.removeAllItems();
				for (int i = 0; i < keyNamePair.length; i++) {
					mInOutField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
				}
				/*
				 * Date date = new Date(inv.getDateInvoiced().getTime()); String date1 = new
				 * java.text.SimpleDateFormat("MM/dd/yyyy").format(date); //String date1 = new
				 * java.text.SimpleDateFormat("dd/MM/yyyy").format(date); //new
				 * java.text.SimpleDateFormat("MM/dd/yyyy").format(date);
				 * invDateField.setValue(""+date1); //========Added by Shusmita on 2019-11-26
				 * //dateField.setValue(inv.getDateInvoiced());
				 * 
				 * //----Ayesha MUser usr=new MUser(Env.getCtx(),inv.getSalesRep_ID(),null);
				 * 
				 * if(usr.getC_BPartner_ID() > 0){ MBPartner bp =new
				 * MBPartner(Env.getCtx(),usr.getC_BPartner_ID(),null);
				 * salesRepField.setValue(bp.getValue()+"-"+bp.getName()); } else{
				 * salesRepField.setValue(usr.getName()); } //end
				 */
			} else {
				// bpartnerSearch.setValue(null);
				bpartnerSearchField.setValue(null);
				// invDateField.setValue(""); //========Added by Shusmita on 2019-11-26
				// dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));

				findShipment(ship_C_Order_ID, Env.ZERO);
			}
		}

		// =================Added by Shusmita on 2019-11-20
		else if (e.getTarget() == costCenterField) {
			costCenter_ID = 0;

			ListItem listitemorgTo = costCenterField.getSelectedItem();
			Object orgToFieldvalue = null;
			KeyNamePair orgToFieldKeyNamePair = null;
			if (listitemorgTo != null) {
				orgToFieldKeyNamePair = (KeyNamePair) listitemorgTo.getValue();
				orgToFieldvalue = orgToFieldKeyNamePair.getKey();
				costCenter_ID = Integer.valueOf(orgToFieldvalue + "").intValue();
			}
		}
		// ==================End by Shusmita on 2019-11-20

		// =================Added by Shusmita on 2020-03-12
		else if (e.getTarget() == priceListField) {
			p_M_PriceList_ID = 0;

			ListItem listitemorgTo = priceListField.getSelectedItem();
			Object orgToFieldvalue = null;
			KeyNamePair orgToFieldKeyNamePair = null;
			if (listitemorgTo != null) {
				orgToFieldKeyNamePair = (KeyNamePair) listitemorgTo.getValue();
				orgToFieldvalue = orgToFieldKeyNamePair.getKey();
				p_M_PriceList_ID = Integer.valueOf(orgToFieldvalue + "").intValue();
			}
		}
		// ==================End by Shusmita on 2020-03-12

		else if (source == prodField) {
			String prodValue = (String) prodField.getValue();

			if (prodValue != null) {
				StringBuffer sql = new StringBuffer("");
				int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

				sql = new StringBuffer("");
				sql.append("select M_Product_ID from M_Product Where AD_Client_ID= " + AD_Client_ID
						+ " AND (lower(versionNo) ='" + prodValue.toLowerCase() + "' or lower(value) ='"
						+ prodValue.toLowerCase() + "')");

				log.fine("InvSQL=" + sql.toString());
				try {
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
					ResultSet rs = pstmt.executeQuery();
					if (rs.next()) {
						m_product_id = rs.getInt(1);
					}
					rs.close();
					pstmt.close();
				} catch (SQLException ex) {
					log.log(Level.SEVERE, sql.toString(), ex);
				}

				if (m_product_id <= 0) {
					FDialog.error(m_WindowNo, form, "Error",
							"Entered Product Code not found. Product Code : " + prodValue);
					invoiceField.setValue(null);
					return;
				}
				if (gross_productList.contains(m_product_id)) {
					FDialog.error(m_WindowNo, form, "Error", "Product already added in the list.");
					return;
				}
				if (p_M_PriceList_ID <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "PriceList not found.");
					return;
				}

				if (M_PriceList_Version_ID <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "PriceList Version not found.");
					return;
				}
				MProduct prod = new MProduct(Env.getCtx(), m_product_id, null);
				prodField.setValue(prod.getValue() + "-" + prod.getName());

				BigDecimal prodPrice = getProdPrice(m_product_id);
				if (prodPrice.compareTo(Env.ZERO) <= 0) {
					FDialog.error(m_WindowNo, form, "Error",
							"Product Price not found. Product : " + prod.getValue() + "-" + prod.getName());
					return;
				}
				prodPriceField.setValue("" + prodPrice);
				prodQtyField.getComponent().getDecimalbox().setFocus(true);

			}

		} else if (source == bpartnerSearchField) {

			String bpValue = (String) bpartnerSearchField.getValue();

			if (bpValue != null) {
				StringBuffer sql = new StringBuffer("");
				int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

				sql = new StringBuffer("");
				sql.append("select C_BPartner_ID from C_BPartner Where AD_Client_ID= " + AD_Client_ID
						+ " AND  lower(value) ='" + bpValue.toLowerCase() + "'");

				log.fine("InvSQL=" + sql.toString());
				try {
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
					ResultSet rs = pstmt.executeQuery();
					if (rs.next()) {
						m_C_BPartner_ID = rs.getInt(1);
					}
					rs.close();
					pstmt.close();
				} catch (SQLException ex) {
					log.log(Level.SEVERE, sql.toString(), ex);
				}

				if (m_C_BPartner_ID <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "Entered BP Code not found. BP Code : " + bpValue);
					invoiceField.setValue(null);
					return;
				}
				MBPartner bp = new MBPartner(Env.getCtx(), m_C_BPartner_ID, null);
				bpartnerSearchField.setValue(bp.getValue() + "-" + bp.getName());

				salesRepField.setFocus(true);

			}
		} else if (source == mInOutField) {
			dispose(); // 23 Mar 10
			ListItem listitem_mInOut = mInOutField.getSelectedItem();
			Object mInOutFieldvalue = null;
			KeyNamePair mInOutFieldKeyNamePair = null;
			if (listitem_mInOut != null) {
				mInOutFieldKeyNamePair = (KeyNamePair) listitem_mInOut.getValue();
				mInOutFieldvalue = mInOutFieldKeyNamePair.getKey();
				ship_C_Order_ID = Integer.valueOf(mInOutFieldvalue + "").intValue();
			}

			StringBuffer sql = new StringBuffer("");
			int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
			String sqlExt1 = "";
			// bpartnerSearch.setValue(null);
			bpartnerSearchField.setValue(null);

			sql = new StringBuffer("");
			sql.append("SELECT bp.c_bpartner_id from m_inout CO "
					+ "INNER JOIN c_bpartner bp ON (bp.c_bpartner_id=CO.c_bpartner_id)" + "where m_inout_ID="
					+ ship_C_Order_ID);

			System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
			log.fine("InvSQL=" + sql.toString());
			Boolean conf = false;
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next()) {
					conf = true;
					m_C_BPartner_ID = rs.getInt(1);
					Object value = rs.getObject(1);
					// bpartnerSearch.setValue(value);

					MBPartner bp = new MBPartner(Env.getCtx(), m_C_BPartner_ID, null);
					bpartnerSearchField.setValue(bp.getValue() + "-" + bp.getName());

				}
				if (conf == false) {
					// FDialog.error(m_WindowNo, form, "Error", "BP not found For this Document
					// Number");
				}

				rs.close();
				pstmt.close();
			} catch (SQLException ex) {
				log.log(Level.SEVERE, sql.toString(), ex);
			}
			// if(conf==true){
			findShipment(ship_C_Order_ID, Env.ZERO);
			// }

		} else if (source == salesRepField) {

			String bpValue = (String) salesRepField.getValue();

			if (bpValue != null) {
				StringBuffer sql = new StringBuffer("");
				int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

				sql = new StringBuffer("");
				sql.append("select AD_User_ID from AD_User Where AD_Client_ID= " + AD_Client_ID
						+ " AND  lower(value) ='" + bpValue.toLowerCase() + "'");

				log.fine("InvSQL=" + sql.toString());
				try {
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
					ResultSet rs = pstmt.executeQuery();
					if (rs.next()) {
						AD_User_ID = rs.getInt(1);
					}
					rs.close();
					pstmt.close();
				} catch (SQLException ex) {
					log.log(Level.SEVERE, sql.toString(), ex);
				}

				if (AD_User_ID <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "Entered Sales Rep not found. Sales Rep : " + bpValue);
					return;
				}
				MUser usr = new MUser(Env.getCtx(), AD_User_ID, null);

				if (usr.getC_BPartner_ID() > 0) {
					MBPartner bp = new MBPartner(Env.getCtx(), usr.getC_BPartner_ID(), null);
					salesRepField.setValue(bp.getValue() + "-" + bp.getName());
				} else {
					salesRepField.setValue(usr.getName());
				}
				prodField.setFocus(true);

			}
		}

		else if (source instanceof Textbox) {
			for (int i = 0; i < enterQtyList.size(); i++) {
				if (source == enterQtyList.get(i)) {
					int M_Product_ID = 0;
					if (typeField.isSelected()) {
						M_Product_ID = ((Integer) gross_productList.get(i)).intValue();
					} else {
						Vector productLine = (Vector) productList.get(i);
						M_Product_ID = ((Integer) productLine.get(0)).intValue();
					}
					MProduct prod = new MProduct(Env.getCtx(), M_Product_ID, null);

					String s_enterQty = ((Textbox) enterQtyList.get(i)).getValue();
					String s_stripQty = ((Textbox) stripQtyList.get(i)).getValue();

					BigDecimal enterQty = Env.ZERO;
					BigDecimal stripQty = Env.ZERO;

					try {
						enterQty = new BigDecimal(s_enterQty);
						if (enterQty.compareTo(Env.ZERO) <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "Entered Qty must be greater than zero for prod : "
									+ prod.getValue() + "-" + prod.getName());
							return;
						}

					} catch (Exception e1) {
						FDialog.error(m_WindowNo, form, "Error",
								"Please enter correct qty for prod : " + prod.getValue() + "-" + prod.getName());
						return;
					}
					if (s_stripQty != null && !s_stripQty.equals("")) {
						stripQty = new BigDecimal(s_stripQty);
						if (stripQty.compareTo(Env.ZERO) > 0) {
							// FDialog.error(m_WindowNo, form, "Error", "Strip Qty must be greater than zero
							// for prod : "+prod.getValue()+"-"+prod.getName());
							// return;
							/*
							 * if(prod.getstrip_qty() != null && prod.getstrip_qty().compareTo(Env.ZERO) >
							 * 0)
							 * stripQty=stripQty.multiply(Env.ONE.divide(prod.getstrip_qty(),2,BigDecimal.
							 * ROUND_HALF_UP)); else{ FDialog.error(m_WindowNo, form, "Error",
							 * "Product Strip Qty Not Found prod : "+prod.getValue()+"-"+prod.getName());
							 * return; }
							 */

						}

					}

					BigDecimal shipQty = enterQty.add(stripQty);

					Textbox shipQtyBox = (Textbox) shipmentQtyList.get(i);
					shipQtyBox.setValue("" + shipQty);

				}

				if (source == stripQtyList.get(i)) {
					int M_Product_ID = 0;
					if (typeField.isSelected()) {
						M_Product_ID = ((Integer) gross_productList.get(i)).intValue();
					} else {
						Vector productLine = (Vector) productList.get(i);
						M_Product_ID = ((Integer) productLine.get(0)).intValue();
					}

					MProduct prod = new MProduct(Env.getCtx(), M_Product_ID, null);

					String s_enterQty = ((Textbox) enterQtyList.get(i)).getValue();
					String s_stripQty = ((Textbox) stripQtyList.get(i)).getValue();

					BigDecimal enterQty = Env.ZERO;
					BigDecimal stripQty = Env.ZERO;

					try {
						stripQty = new BigDecimal(s_stripQty);
						if (stripQty.compareTo(Env.ZERO) <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "Strip Qty must be greater than zero for prod : "
									+ prod.getValue() + "-" + prod.getName());
							return;
						}
						/*
						 * if(prod.getstrip_qty() != null && prod.getstrip_qty().compareTo(Env.ZERO) >
						 * 0)
						 * stripQty=stripQty.multiply(Env.ONE.divide(prod.getstrip_qty(),2,BigDecimal.
						 * ROUND_HALF_UP)); else{ FDialog.error(m_WindowNo, form, "Error",
						 * "Product Strip Qty Not Found for prod : "+prod.getValue()+"-"+prod.getName())
						 * ; return; }
						 */

					} catch (Exception e1) {
						FDialog.error(m_WindowNo, form, "Error",
								"Please enter correct qty for prod : " + prod.getValue() + "-" + prod.getName());
						return;
					}
					if (s_enterQty != null && !s_enterQty.equals("")) {
						enterQty = new BigDecimal(s_enterQty);
					}

					BigDecimal shipQty = enterQty.add(stripQty);

					Textbox shipQtyBox = (Textbox) shipmentQtyList.get(i);
					shipQtyBox.setValue("" + shipQty);
				}
			}

		}

		// OK
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			if (productList.size() != 0) {
				rMA__isCheck();
			} else {

				FDialog.error(m_WindowNo, form, "Error", "No Product Line Found.");
				isEntered = false;
				return;

			}

		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		}
	 
		else {
			System.out.println(
					"AnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSE");

			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				createMainPanel();
				enableOK();
			}
		}
	}

	int p_M_InOut_ID = 0;
	int p_M_PriceList_ID = 0;

	private void getPriceLists(int org_ID) {

		p_M_PriceList_ID = 0;

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		/*
		 * String isSO="N"; if(IsSOTrx==true){ isSO="Y"; }
		 */

		sql = new StringBuffer("");
		// sql.append( "select * from M_PriceList where isSoPricelist='Y' and
		// isActive='Y' and ad_client_id=" +AD_Client_ID);
		sql.append(
				"select * from  M_PriceList where isSoPricelist='Y' and isActive='Y' and ad_client_id=" + AD_Client_ID); // +"
																															// and
																															// ad_org_ID="+org_ID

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

	int M_PriceList_Version_ID = 0;

	private void M_PriceList_Version() {

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		Timestamp date_order = (Timestamp) dateField.getValue();

		sql = new StringBuffer("");
		sql.append("SELECT   M_PriceList_Version_ID,name from M_PriceList_Version where ad_client_id=" + AD_Client_ID
				+ " and M_priceList_ID = " + p_M_PriceList_ID + " and validfrom = "
				+ "(Select max(validfrom) from M_PriceList_Version where isActive='Y' and M_priceList_ID = "
				+ p_M_PriceList_ID + " and validfrom <= '" + date_order + "')");

		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				M_PriceList_Version_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}

	private BigDecimal getProdPrice(int prodId) {

		BigDecimal prodPrice = Env.ZERO;

		StringBuffer sql1 = new StringBuffer("");

		sql1.append("select mp.pricestd as pricelist from M_ProductPrice mp "
				+ " INNER JOIN M_Product p ON (p.M_Product_ID=mp.M_Product_ID)  where" + " M_PriceList_Version_ID= "
				+ M_PriceList_Version_ID + " AND  p.M_Product_ID =" + prodId);

		log.fine("InvSQL=" + sql1.toString());
		Boolean conf1 = false;
		try {
			PreparedStatement pstmt1 = DB.prepareStatement(sql1.toString(), null);
			ResultSet rs1 = pstmt1.executeQuery();
			while (rs1.next()) {
				prodPrice = rs1.getBigDecimal(1);
			}

			rs1.close();
			pstmt1.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql1.toString(), ex);
		}

		return prodPrice;
	}

	private void createInvoice(String trxName) {

		Timestamp DateTrx = (Timestamp) dateField.getValue();

		getPriceLists(AD_Org_ID);// getPriceLists();
		if (p_M_InOut_ID == 0)
			throw new IllegalArgumentException("No Shipment");
		MInOut ship = new MInOut(Env.getCtx(), p_M_InOut_ID, trxName);
		if (ship.get_ID() == 0)
			throw new IllegalArgumentException("Shipment not found");
		if (!MInOut.DOCSTATUS_Completed.equals(ship.getDocStatus()))
			throw new IllegalArgumentException("Shipment not completed");

		MInvoice invoice = new MInvoice(ship, null);
		invoice.setDocStatus(invoice.DOCSTATUS_Drafted);
		invoice.setDocAction(invoice.DOCACTION_Complete);
		invoice.setDateInvoiced(DateTrx);
		invoice.setDateAcct(DateTrx);
		// invoice.setUser1_ID(costCenter_ID); //=========Added on 2019-11-20 by
		// Shusmita

		int C_DocType_ID = 0;
		if (IsSOTrx == true) {
			C_DocType_ID = getDocType("AR Credit Memo"); // 1000005;//1000004;
		} else {
			C_DocType_ID = getDocType("AP Credit Memo"); // 1000007;//1000006;
		}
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
			MInOutLine sLine = shipLines[i];
			if (sLine.getM_RMALine_ID() > 0) {
				MInvoiceLine line = new MInvoiceLine(invoice);
				line.setShipLine(sLine);
				if (sLine.sameOrderLineUOM())
					line.setQtyEntered(sLine.getQtyEntered());
				else
					line.setQtyEntered(sLine.getMovementQty());
				line.setQtyInvoiced(sLine.getMovementQty());
				line.setTax();// --ayesha
				if (!line.save()) {
					info = info + " Can not save Invoice";
					isCommit = false;
				}
			}
		}

		// ======================Newly Added=======================
		int LineNo = 9000000;

		for (int i = 0; i < product_discount_list.size() && isCommit != false; i++) {
			Vector shipmentlineProductLine = (Vector) product_discount_list.get(i);

			BigDecimal salesQty1 = Env.ZERO;
			int m_prod_ID = (Integer) shipmentlineProductLine.get(0);
			salesQty1 = (BigDecimal) shipmentlineProductLine.get(1);

			MInvoiceLine line = new MInvoiceLine(invoice);

			line.setM_Product_ID(m_prod_ID);
			MProduct mp = new MProduct(Env.getCtx(), m_prod_ID, trxName);
			line.setC_UOM_ID(mp.getC_UOM_ID());
			line.setM_AttributeSetInstance_ID(0);
			line.setPrice(Env.ZERO);
			line.setQty(salesQty1);
			line.setLine(LineNo);
			line.setPriceList(getPrice(m_prod_ID, invoice.getM_PriceList_ID()));

			if (!line.save()) {
				isCommit = false;
				info = info + "\n<font color=red size=3>Error : Invoice Line for discount Prod not Saved.\n" + "";
			} else {
				LineNo += 10;
			}
		}

		for (int i = 0; i < charge_discount_list.size() && isCommit != false; i++) {

			Vector shipmentlineProductLine = (Vector) charge_discount_list.get(i);

			BigDecimal salesQty1 = Env.ZERO;
			int C_Charge_ID = (Integer) shipmentlineProductLine.get(0);
			salesQty1 = (BigDecimal) shipmentlineProductLine.get(1);
			String disc_type = String.valueOf(shipmentlineProductLine.get(2));

			MInvoiceLine line = new MInvoiceLine(invoice);

			line.setC_Charge_ID(C_Charge_ID);
			line.setPrice(salesQty1);
			line.setLine(LineNo);
			line.setQty(Env.ONE);
			line.setDescription(disc_type);

			if (!line.save()) {
				isCommit = false;
				info = info + "\n<font color=red size=3>Error : Invoice Line for discount Charge not Saved.\n" + "";
			} else {
				LineNo += 10;
			}

		}
		// ======================Newly Added=======================

		String inv = invoice.getDocumentNo();
		invoice.setDocAction(invoice.DOCACTION_Complete);

		boolean isProcessed = false;
		try {

			isProcessed = invoice.processIt(invoice.DOCACTION_Complete);
			if (isProcessed) {
				invoice.setDocStatus("CO");
				invoice.save();
				global_Info = global_Info + " Invoice Doc No : " + invoice.getDocumentNo() + "\n";

				// =======================Allocation Entry

				BigDecimal writeOffAmt = Env.ZERO;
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
				// =====End Allocation Save
			} else {
				isCommit = false;
				info = info + " Can not save Invoice";

			}
		} catch (Exception ex) {
			isSave = false;
			isCommit = false;
		}
	}

	private BigDecimal getUnAllocatedAmount(int C_Invoice_ID) {
		BigDecimal alloacted = Env.ZERO;

		String sql = " Select abs(sum(al.amount+writeoffamt))" + " from 	C_invoice inv"
				+ " join C_AllocationLine al on (inv.C_Invoice_ID=al.C_invoice_ID)"
				+ " join C_AllocationHdr ah on (ah.C_AllocationHdr_ID=al.C_AllocationHdr_ID)"
				+ " where inv.C_Invoice_ID=" + C_Invoice_ID + " and ah.docstatus in ('CO','CL') ";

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

	private int getTax() {
		int tax_select_ID = 0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		Boolean firstTaxID = true;
		String sql = "";
		try {
			sql = ("select C_Tax_ID,name,rate from  C_Tax" +
			// " where issalestax='Y' AND isDefault='Y' AND AD_Client_ID=" +AD_Client_ID+
					" where  issalestax='Y' " // "AND isDefault='Y' "
					+ " AND AD_Client_ID=" + AD_Client_ID + " AND isActive='Y' " + // AND AD_Org_ID = " +AD_Org_ID +
					// " AND isActive='Y' AND AD_Org_ID = " +AD_Org_ID +
					" order by C_Tax_ID");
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

	private int getRMA_Type(String name) {
		int type_ID = 0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		Boolean firstTaxID = true;
		String sql = "";
		try {
			sql = ("select M_RMAType_ID,name from M_RMAType " + " where AD_Client_ID=" + AD_Client_ID
					+ " AND isActive='Y' AND lower(name) = '" + name.toLowerCase() + "'");
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				type_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return type_ID;
	}

	private void gross_createInvoice(String trxName) {

		Timestamp DateTrx = (Timestamp) dateField.getValue();
		int tax_select_id = getTax();

		getPriceLists(AD_Org_ID);
		if (p_M_InOut_ID == 0)
			throw new IllegalArgumentException("No Shipment");
		MInOut ship = new MInOut(Env.getCtx(), p_M_InOut_ID, trxName);
		if (ship.get_ID() == 0)
			throw new IllegalArgumentException("Shipment not found");
		if (!MInOut.DOCSTATUS_Completed.equals(ship.getDocStatus()))
			throw new IllegalArgumentException("Shipment not completed");

		MInvoice invoice = new MInvoice(ship, null);
		invoice.setDocStatus(invoice.DOCSTATUS_Drafted);
		invoice.setDocAction(invoice.DOCACTION_Complete);
		invoice.setDateInvoiced(DateTrx);
		invoice.setDateAcct(DateTrx);
		// invoice.setUser1_ID(costCenter_ID); //=========Added on 2019-11-20 by
		// Shusmita

		int C_DocType_ID = 0;
		C_DocType_ID = 1000005;// 1000004;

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
			MInOutLine sLine = shipLines[i];
			if (sLine.getM_RMALine_ID() > 0) {
				/*
				 * BigDecimal bonusQty=Env.ZERO; for (int j = 0; j <
				 * product_discount_list.size() && isCommit!=false; j++) { Vector
				 * shipmentlineProductLine=(Vector)product_discount_list.get(j);
				 * 
				 * BigDecimal salesQty1 =Env.ZERO; int
				 * m_prod_ID=(Integer)shipmentlineProductLine.get(0); if(sLine.getM_Product_ID()
				 * == m_prod_ID) bonusQty = (BigDecimal)shipmentlineProductLine.get(1); }
				 * BigDecimal invQty=sLine.getMovementQty().subtract(bonusQty);
				 * if(invQty.compareTo(Env.ZERO) <= 0){ continue; }
				 */
				MInvoiceLine line = new MInvoiceLine(invoice);
				line.setShipLine(sLine);
				line.setC_Tax_ID(tax_select_id);
				if (sLine.sameOrderLineUOM())
					line.setQtyEntered(sLine.getQtyEntered());
				else
					line.setQtyEntered(sLine.getMovementQty());
				line.setQtyInvoiced(sLine.getMovementQty());
				if (!line.save()) {
					info = info + " Can not save Invoice";
					isCommit = false;
				}
			}
		}
		/*
		 * //======================Newly Added======================= int
		 * LineNo=9000000;
		 * 
		 * for (int i = 0; i < product_discount_list_schema.size() && isCommit!=false;
		 * i++) { Vector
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
		 * 
		 * if(!line.save()) { isCommit=false; info=
		 * info+"\n<font color=red size=3>Error : Invoice Line for discount Prod not Saved.\n"
		 * +""; } else { LineNo +=10; } }
		 * 
		 * //======================Newly Added=======================
		 */

		String inv = invoice.getDocumentNo();
		invoice.setDocAction(invoice.DOCACTION_Complete);

		boolean isProcessed = false;
		try {

			isProcessed = invoice.processIt(invoice.DOCACTION_Complete);
			if (isProcessed) {
				invoice.setDocStatus("CO");
				invoice.save();
				global_Info = global_Info + " Invoice Doc No : " + invoice.getDocumentNo() + "\n";
			} else {
				isCommit = false;
				info = info + " Can not save Invoice";

			}
		} catch (Exception ex) {
			isSave = false;
			isCommit = false;

		}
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

	ArrayList selectedProdList = new ArrayList();
	ArrayList discountList = new ArrayList();
	ArrayList product_discounts = new ArrayList();
	BigDecimal totalDiscount = Env.ZERO;
	HashMap prod_discounts = new HashMap();
	ArrayList product_discount_list = new ArrayList();
	ArrayList charge_discount_list = new ArrayList();
	HashMap selectedProdList_map = new HashMap();
	// ArrayList product_discount_list_schema=new ArrayList();

	private void rMA__isCheck() {

		try {
			p_M_InOut_ID = 0;

			String isPeriodOpen = isPeriodOpen();
			if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
				isPeriodOpen = "Invoice Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				isEntered = false;
				return;
			}

			// ===========Added by Shusmita on 26-11-2019
			Timestamp now = new Timestamp(System.currentTimeMillis());

			if (!MPeriod.isOpen(Env.getCtx(), now, MDocType.DOCBASETYPE_MaterialDelivery)) {
				isPeriodOpen = "Shipment Period is not opened yet,Can not continue. <br>" + now;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				isEntered = false;
				return;
			}
			int M_LocatorTo_ID = 0;
			M_LocatorTo_ID = M_Locator_ID;

			if (M_LocatorTo_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "select locator");
				isEntered = false;
				return;
			}

			MBPartner mBPartner = null;
			if (m_C_BPartner_ID != 0) {
				mBPartner = new MBPartner(ctx, m_C_BPartner_ID, null);
			}
			if (mBPartner == null) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "select Bussness Parner to whom you want to sell.");
				isEntered = false;// 29 July 09
				return;
			}

			String givenMovementList_msg = "<b><font size=1>Confirm Return Qty.</font></b>";
			givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>" + "<tr BGCOLOR='#C0C0C0'>"
					+ "<td><font size=1>Product</font></td>";
			givenMovementList_msg = givenMovementList_msg + "<td><font size=1>Available Qty</font></td>"
					+ "<td><font size=1>ReturnQty</font></td>" + "</tr>";

			BigDecimal TotalQty = Env.ZERO;
			BigDecimal gradTotalPrice = Env.ZERO;
			String productName = "";
			MProduct product1 = null;
			Timestamp dateOrdered = (Timestamp) dateField.getValue();

			HashMap hm = new HashMap();
			HashMap salesMap = new HashMap();
			// validations
			boolean isAtLeastOneSelected = false;

			selectedProdList.clear();
			selectedProdList_map.clear();
			discountList.clear();
			product_discounts.clear();
			prod_discounts.clear();
			product_discount_list.clear();
			charge_discount_list.clear();
			totalDiscount = Env.ZERO;
			String orderLineID = "";
			int C_Order_ID = 0;
			String discountProductID = "";
			String discountChargeID = "";
			String discount_type = "";

			for (int i = 0; i < productList.size(); i++) {

				Vector productLine = (Vector) productList.get(i);
				rcount = (i + 1);
				System.out.println(productLine);

				if (isSelectionSelected(m_deleteList.get(i))) {
					TotalQty = Env.ZERO;
					isAtLeastOneSelected = true;
					int M_Product_ID = ((Integer) productLine.get(0)).intValue();
					product1 = new MProduct(Env.getCtx(), M_Product_ID, null);
					productName = product1.getName();

					BigDecimal m_AvlQty = Env.ZERO;
					String mAttributeSetInstanceFromDesc = "";
					BigDecimal salesQty = Env.ZERO;
					try {
						salesQty = new BigDecimal(((Textbox) shipmentQtyList.get(i)).getValue());
					} catch (Exception e111) {
						System.out.println("Exception:" + e111.getMessage());
						String msg = "Give correct Entry for <font color=blue> " + product1.getValue() + " - "
								+ product1.getName() + "</font>";
						FDialog.error(m_WindowNo, form, "Error", msg);
						return;
					}

					int inout_line = (Integer) productLine.get(6);
					BigDecimal returnedQty = getAlreadyReturnedQty(inout_line);

					BigDecimal shipavl1 = (BigDecimal) productLine.get(4);
					BigDecimal shipavl = (shipavl1.subtract(returnedQty)); // .subtract(salesQty);

					if (salesQty.compareTo(shipavl) == 1) {
						String msg = "Return Qty  must be less than or equal to avlQty for <br> <font color=blue>"
								+ product1.getValue() + " - " + product1.getName() + "</font>";
						FDialog.error(m_WindowNo, form, "Error", msg);
						isEntered = false;
						return;
					}

					if (salesQty.compareTo(shipavl1) == 1) {
						String msg = "Return Qty  must be less than or equal to avlQty for <br> <font color=blue>"
								+ product1.getValue() + " - " + product1.getName() + "</font>";
						FDialog.error(m_WindowNo, form, "Error", msg);
						isEntered = false;
						return;
					}
					if (salesQty.compareTo(Env.ZERO) <= 0) {
						String msg = "Return Qty must be greater than Zero for <br> <font color=blue>"
								+ product1.getValue() + " - " + product1.getName() + "</font>";
						FDialog.error(m_WindowNo, form, "Error", msg);
						isEntered = false;// 29 July 09
						return;
					}

					int c_orderline_ID = ((Integer) productLine.get(7)).intValue();
					MOrderLine ol = new MOrderLine(Env.getCtx(), c_orderline_ID, null);
					C_Order_ID = ol.getC_Order_ID();

					BigDecimal order_returnedQty = getAlreadyReturnedQty_Order(c_orderline_ID);

					BigDecimal qtyAfterReturn = (ol.getQtyOrdered().subtract(order_returnedQty)).subtract(salesQty);

					Vector line = new Vector();
					line.add(c_orderline_ID);
					line.add(qtyAfterReturn);

					selectedProdList.add(line);

					String key = "" + c_orderline_ID;
					if (!selectedProdList_map.containsKey(key)) {
						selectedProdList_map.put(key, qtyAfterReturn);

						if (orderLineID.equals(""))
							orderLineID = "" + c_orderline_ID;
						else
							orderLineID = orderLineID + "," + c_orderline_ID;

					} else {
						BigDecimal preAmt = ((BigDecimal) selectedProdList_map.get(key)).subtract(salesQty);
						selectedProdList_map.put(key, preAmt);
					}

					givenMovementList_msg = givenMovementList_msg + "" + "<tr>" + "<td BGCOLOR='#87AFC7'><font size=-2>"
							+ product1.getValue() + " - " + productName + "</font></td>";
					givenMovementList_msg = givenMovementList_msg + "<td BGCOLOR='#4E9258'><font size=-2>" + shipavl
							+ "</font></td>" + "<td BGCOLOR='#66FFCC'><font size=-2>" + salesQty + "</font></td>"
							+ "</tr>";
				}

			}
			if (!isAtLeastOneSelected) {
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Select at least 1 Product.");
				return;
			}

			givenMovementList_msg = givenMovementList_msg + "</table>";
			givenMovementList_msg = givenMovementList_msg + "<table> </br>";
			givenMovementList_msg = givenMovementList_msg; // ==+discount_msg;

			MInOut mInout = new MInOut(Env.getCtx(), ship_C_Order_ID, null);
			IsSOTrx = mInout.isSOTrx();
			int C_DocType_ID = 0;

			if (IsSOTrx == true) {
				DocType_ID = getDocType("MM Customer Return");
				int m_rmatype_id = getRMA_Type("Return");
				C_DocType_ID = getDocType("Customer Return Material");
				String RmaName = "Customer Return";
				MovementType = "C+";

				if (m_rmatype_id <= 0) {
					String msg = "RMA Type 'Return' not found ";
					FDialog.error(m_WindowNo, form, "Error", msg);
					isEntered = false;
					return;
				}
				if (DocType_ID <= 0) {
					String msg = "Document Type 'MM Customer Return' not found ";
					FDialog.error(m_WindowNo, form, "Error", msg);
					isEntered = false;
					return;
				}

				if (C_DocType_ID <= 0) {
					String msg = "Document Type 'Customer Return Material' not found ";
					FDialog.error(m_WindowNo, form, "Error", msg);
					isEntered = false;
					return;
				}
			} else {
				DocType_ID = getDocType("MM Vendor Return");
				int m_rmatype_id = getRMA_Type("Vendor RMA");
				C_DocType_ID = getDocType("Vendor Return Material");

				String RmaName = "Vendor Return";
				MovementType = "V-";

				if (m_rmatype_id <= 0) {
					String msg = "RMA Type 'Vendor RMA' not found ";
					FDialog.error(m_WindowNo, form, "Error", msg);
					isEntered = false;
					return;
				}
				if (DocType_ID <= 0) {
					String msg = "Document Type 'MM Vendor Return' not found ";
					FDialog.error(m_WindowNo, form, "Error", msg);
					isEntered = false;
					return;
				}

				if (C_DocType_ID <= 0) {
					String msg = "Document Type 'Vendor Return Material' not found ";
					FDialog.error(m_WindowNo, form, "Error", msg);
					isEntered = false;
					return;
				}
			}
			//
			if (ship_C_Order_ID > 0) {
				String sql = " select distinct ci.c_invoice_ID  from c_invoice ci where "
						+ " exists (select 1 from c_invoiceline cil "
						+ " where exists (select 1 from m_inoutline mil where mil.isactive ='Y' and mil.M_Inout_ID = "
						+ ship_C_Order_ID + ")" + " and cil.c_invoice_ID = ci.c_invoice_ID )"
						+ " and ci.docstatus in ('CO', 'CL') " + " and ci.ad_client_ID = " + AD_Client_ID;
				m_Invoice_ID = DB.getSQLValue(null, sql);
				if (m_Invoice_ID <= 0) {
					String msg = "Invoice Not found/ Not completed yet  ";
					FDialog.error(m_WindowNo, form, "Error", msg);
					isEntered = false;
					return;
				}
			}
			//

			try {
				FDialog.ask(m_WindowNo, form, "", givenMovementList_msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							rMA_Save();
						} else {
							isEntered = false;
							return;
						}
					}
				});
			} catch (Exception e) {

			}

		} catch (Exception e1) {
			e1.printStackTrace();
		}

	}

	private void rMAGross__isCheck() {

		try {
			String isPeriodOpen = isPeriodOpen();
			if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
				isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				isEntered = false;
				return;
			}

			MBPartner mBPartner = null;
			if (m_C_BPartner_ID != 0) {
				mBPartner = new MBPartner(ctx, m_C_BPartner_ID, null);
			}
			if (mBPartner == null) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "select Bussness Parner.");
				isEntered = false;// 29 July 09
				return;
			}

			if (AD_User_ID == 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "select Sales Rep.");
				isEntered = false;// 29 July 09
				return;
			}

			String givenMovementList_msg = "<b><font size=1>Confirm Return Qty.</font></b>";
			givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>" + "<tr BGCOLOR='#C0C0C0'>"
					+ "<td><font size=1>Product</font></td>";
			givenMovementList_msg = givenMovementList_msg + "<td><font size=1>Return Qty</font></td>" + "</tr>";

			MProduct product1 = null;
			Timestamp dateOrdered = (Timestamp) dateField.getValue();

			// validations
			boolean isAtLeastOneSelected = false;

			for (int i = 0; i < gross_productList.size(); i++) {
				if (isSelectionSelected(m_deleteList.get(i))) {
					isAtLeastOneSelected = true;
					int M_Product_ID = ((Integer) gross_productList.get(i)).intValue();
					product1 = new MProduct(Env.getCtx(), M_Product_ID, null);

					BigDecimal salesQty = Env.ZERO;

					try {
						salesQty = new BigDecimal(((Textbox) shipmentQtyList.get(i)).getValue());
					} catch (Exception e111) {
						System.out.println("Exception:" + e111.getMessage());
						String msg = "Give correct Entry for <font color=blue> " + product1.getValue() + " - "
								+ product1.getName() + "</font>";
						FDialog.error(m_WindowNo, form, "Error", msg);
						return;
					}

					if (salesQty.compareTo(Env.ZERO) <= 0) {
						String msg = "Return Qty must be greater than Zero for <br> <font color=blue>"
								+ product1.getValue() + " - " + product1.getName() + "</font>";
						FDialog.error(m_WindowNo, form, "Error", msg);
						return;
					}

					givenMovementList_msg = givenMovementList_msg + "" + "<tr>" + "<td BGCOLOR='#87AFC7'><font size=-2>"
							+ product1.getValue() + " - " + product1.getName() + "</font></td>";
					givenMovementList_msg = givenMovementList_msg + "<td BGCOLOR='#66FFCC'><font size=-2>" + salesQty
							+ "</font></td>" + "</tr>";

				}

			}
			if (!isAtLeastOneSelected) {
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Select at least one.");
				return;
			}

			givenMovementList_msg = givenMovementList_msg + "</table>";
			givenMovementList_msg = givenMovementList_msg + "<table> </br>";

			try {
				FDialog.ask(m_WindowNo, form, "", givenMovementList_msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							rMAGross_Save();
						} else {
							isEntered = false;
							return;
						}
					}
				});
			} catch (Exception e) {

			}

		} catch (Exception e1) {
			e1.printStackTrace();
		}

	}

	public String getProductReturnDiscount(int C_Order_ID, String type) {

		StringBuffer sql = new StringBuffer("");
		String sqlExt1 = "";
		String discountmsg = "";

		ArrayList data_disc = new ArrayList();

		sql = new StringBuffer("");

		if (type.equals("P")) {
			sql.append(" Select M_Product_ID,sum(qtyordered-returnQty-notShippedReturnQty) as qtyReturn From ("
					+ " SELECT 	M_Product_ID,(qtyordered) qtyordered " + " ,coalesce((  SELECT 	SUM(rl.movementQty) "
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
					+ " AND line >= 9000000 and rl.M_Product_ID=ol.M_Product_ID" + "  AND r.C_Order_ID=" + C_Order_ID
					+ "  AND r.DocStatus IN ('CO','CL') "
					+ " and (Select docbasetype from C_DocType where C_DocType_ID=r.C_DocType_ID)::text='ARC'"
					+ ") as notShippedReturnQty " + " from 	C_OrderLine  ol "
					+ " join C_Order ordr on (ordr.C_Order_ID=ol.C_Order_ID) "
					// + " join M_Inout io on (io.C_Order_ID=ordr.C_Order_ID and io.docstatus in
					// ('CO','CL')) "
					+ " WHERE 	ordr.C_Order_ID=" + C_Order_ID + " and ol.M_Product_ID > 0 " + " and line >= 9000000 "
					+ " order by M_Product_ID )p " + "  group by M_Product_ID"
					+ " Having sum(qtyordered-returnQty-notShippedReturnQty)  > 0");
		} else {
			if (type.equals("C")) {
				sql.append("Select C_Charge_ID,sum(qtyordered)-sum(returnQty) as qtyReturn,dsc "
						+ " from ( Select C_Charge_ID,sum(qtyordered) as qtyordered,dsc"
						+ " ,coalesce(( SELECT 	SUM(rl.linenetamt) " + " FROM 	C_InvoiceLine rl "
						+ " JOIN C_Invoice r ON (r.C_Invoice_ID = rl.C_Invoice_ID) "
						+ " WHERE r.Processed = 'Y' AND r.DocStatus IN ('CO','CL')"
						+ " AND line >= 9000000 and rl.C_Charge_ID=p.C_Charge_ID "
						+ " AND (r.C_Invoice_ID in ( SELECT distinct r.C_Invoice_ID" + " FROM 	C_InvoiceLine rl "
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
						+ " ),0) as returnQty" + " From (" + " SELECT 	ol.C_Charge_ID,(linenetamt) qtyordered"

						+ " ,(Select discount_category from M_DiscountSchema where M_DiscountSchema_ID=ol.M_DiscountSchema_ID) as dsc"
						+ " from 	C_OrderLine  ol " + " join C_Order ordr on (ordr.C_Order_ID=ol.C_Order_ID) "
						+ " WHERE 	ordr.C_Order_ID=" + C_Order_ID + " and ol.C_Charge_ID > 0 " + " and line >= 9000000"
						+ " order by ol.C_Charge_ID)p " + " Group By C_Charge_ID,dsc)t Group By C_Charge_ID,dsc "
						+ " Having sum(qtyordered-returnQty)  != 0  ");
			}
		}
		System.out.println("getOrderLineinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {

				if (type.equals("P")) {
					MProduct prod = new MProduct(Env.getCtx(), rs.getInt(1), null);
					discountmsg = discountmsg + "" + "<tr>" + "<td BGCOLOR='#ADD8E6'><font size=-2>" + prod.getValue()
							+ "-" + prod.getName() + "</font></td>" + "<td BGCOLOR='#ADD8E6'><font size=-2>"
							+ rs.getBigDecimal(2) + "</font></td>" + "<td BGCOLOR='#ADD8E6'><font size=-2>"
							+ rs.getBigDecimal(2) + "</font></td>" + "</tr>";
					Vector line = new Vector();
					line.add(rs.getInt(1));
					line.add(rs.getBigDecimal(2));

					product_discount_list.add(line);

				}
				if (type.equals("C")) {
					MCharge prod = new MCharge(Env.getCtx(), rs.getInt(1), null);
					discountmsg = discountmsg + "" + "<tr>" + "<td BGCOLOR='#D8BFD8'><font size=-2>" + prod.getName()
							+ "-" + rs.getString(3) + "</font></td>" + "<td BGCOLOR='#D8BFD8'><font size=-2>"
							+ rs.getBigDecimal(2) + "</font></td>" + "<td BGCOLOR='#D8BFD8'><font size=-2>"
							+ rs.getBigDecimal(2) + "</font></td>" + "</tr>";
					;
					Vector discLine = new Vector();
					discLine.add(prod.getC_Charge_ID());
					discLine.add(rs.getBigDecimal(2));
					discLine.add(rs.getString(3));

					charge_discount_list.add(discLine);
				}
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return discountmsg;
	}

	public BigDecimal getDiscountAmt(int C_Order_ID, int discountProductID, String type, String disc_cat) {

		StringBuffer sql = new StringBuffer("");
		String sqlExt1 = "";

		BigDecimal totalQty = Env.ZERO;

		sql = new StringBuffer("");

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
					+ " join C_Order ordr on (ordr.C_Order_ID=ol.C_Order_ID) " + " WHERE 	ordr.C_Order_ID="
					+ C_Order_ID + " and ol.M_Product_ID > 0 " + " and line >= 9000000 and M_Product_ID = "
					+ discountProductID + " )p " + " Having sum(qtyordered-returnQty-notShippedReturnQty)  > 0");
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

	public String getDiscountRemoved(int C_Order_ID, String discountProductID, String type, String discountType) {

		StringBuffer sql = new StringBuffer("");
		String sqlExt1 = "";
		String discountmsg = "";

		sql = new StringBuffer("");

		if (type.equals("P")) {
			sql.append(" Select M_Product_ID,sum(qtyordered-returnQty-notShippedReturnQty) as qtyReturn From ("
					+ " SELECT 	M_Product_ID,(qtyordered) qtyordered " + " ,coalesce((  SELECT 	SUM(rl.movementQty) "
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
					+ " AND line >= 9000000 and rl.M_Product_ID=ol.M_Product_ID " + "  AND r.C_Order_ID=" + C_Order_ID
					+ "  AND r.DocStatus IN ('CO','CL') "
					+ " and (Select docbasetype from C_DocType where C_DocType_ID=r.C_DocType_ID)::text='ARC'"
					+ ") as notShippedReturnQty " + " from 	C_OrderLine  ol "
					+ " join C_Order ordr on (ordr.C_Order_ID=ol.C_Order_ID) " + " WHERE 	ordr.C_Order_ID="
					+ C_Order_ID + " and ol.M_Product_ID > 0 " + " and line >= 9000000 and M_Product_ID not in ( "
					+ discountProductID + ")" + " order by M_Product_ID )p " + "  group by M_Product_ID"
					+ " Having sum(qtyordered-returnQty-notShippedReturnQty)  > 0");
		} else {
			if (type.equals("C")) {
				sql.append(
						"Select C_Charge_ID,sum(qtyordered)-sum(returnQty) as qtyordered,dsc from( Select C_Charge_ID,sum(qtyordered) as qtyordered,dsc "
								+ " ,coalesce(( SELECT 	SUM(rl.linenetamt) " + " FROM 	C_InvoiceLine rl "
								+ " JOIN C_Invoice r ON (r.C_Invoice_ID = rl.C_Invoice_ID) "
								+ " WHERE r.Processed = 'Y' AND r.DocStatus IN ('CO','CL')"
								+ " AND line >= 9000000 and rl.C_Charge_ID=p.C_Charge_ID "
								+ " AND (r.C_Invoice_ID in ( SELECT distinct r.C_Invoice_ID"
								+ " FROM 	C_InvoiceLine rl "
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
								+ " ),0) as returnQty" + " From (" + " SELECT 	ol.C_Charge_ID,(linenetamt) qtyordered"
								+ "	,(Select discount_category from M_DiscountSchema where M_DiscountSchema_ID=ol.M_DiscountSchema_ID) as dsc"
								+ " from 	C_OrderLine  ol " + " join C_Order ordr on (ordr.C_Order_ID=ol.C_Order_ID) "
								+ " WHERE 	ordr.C_Order_ID=" + C_Order_ID + " and ol.C_Charge_ID > 0 "
								+ " and line >= 9000000 and (ol.C_Charge_ID not in ( " + discountProductID + ")"
								+ "  or (Select discount_category from M_DiscountSchema where M_DiscountSchema_ID=ol.M_DiscountSchema_ID) not in ("
								+ discountType + "))" + " order by ol.C_Charge_ID)p "
								+ " Group By C_Charge_ID,dsc) t Group By C_Charge_ID,dsc"
								+ " Having sum(qtyordered-returnQty)  != 0  ");
			}
		}
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(2) != null) {

					BigDecimal diffDisc_amt = rs.getBigDecimal(2);
					if (diffDisc_amt.compareTo(Env.ZERO) != 0) {
						if (type.equals("P")) {
							MProduct prod = new MProduct(Env.getCtx(), rs.getInt(1), null);
							discountmsg = discountmsg + "" + "<tr>" + "<td BGCOLOR='#ADD8E6'><font size=-2>"
									+ prod.getValue() + "-" + prod.getName() + "</font></td>"
									+ "<td BGCOLOR='#ADD8E6'><font size=-2>" + diffDisc_amt + "</font></td>"
									+ "<td BGCOLOR='#ADD8E6'><font size=-2>" + diffDisc_amt + "</font></td>" + "</tr>";
							Vector discLine = new Vector();
							discLine.add(prod.getM_Product_ID());
							discLine.add(diffDisc_amt);

							product_discount_list.add(discLine);

						}
						if (type.equals("C")) {
							MCharge prod = new MCharge(Env.getCtx(), rs.getInt(1), null);
							discountmsg = discountmsg + "" + "<tr>" + "<td BGCOLOR='#D8BFD8'><font size=-2>"
									+ prod.getName() + "-" + rs.getString(3) + "</font></td>"
									+ "<td BGCOLOR='#D8BFD8'><font size=-2>" + diffDisc_amt + "</font></td>"
									+ "<td BGCOLOR='#D8BFD8'><font size=-2>" + diffDisc_amt + "</font></td>" + "</tr>";
							Vector discLine = new Vector();
							discLine.add(prod.getC_Charge_ID());
							discLine.add(diffDisc_amt);
							discLine.add(rs.getString(3));
							charge_discount_list.add(discLine);
						}
					}
				}
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return discountmsg;
	}

	public ArrayList getOrderLineOfSelectedShipment(String selectedList, int C_Order_ID) {

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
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
				+ " join C_Order ordr on (ordr.C_Order_ID=ol.C_Order_ID) " + " WHERE ordr.C_Order_ID=" + C_Order_ID
				+ " and line < 9000000 and C_OrderLine_ID not in (" + selectedList + ")");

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

	int DocType_ID = 0;
	Boolean isCommit = true;

	private void rMA_Save() {

		try {
			// get current timestamp
			Timestamp now = new Timestamp(System.currentTimeMillis());
			// get dated timestamp
			Timestamp DateTrx = (Timestamp) dateField.getValue();
			int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
			// Organization
			Object orgFieldvalue = null;
			orgFieldvalue = orgField.getValue();
			int AD_Org_ID = Integer.valueOf(orgFieldvalue + "").intValue();
			// Locator
			Object locatorFieldvalue = null;
			ListItem listitem = locatorField.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair = null;
			int M_Locator_ID = 0;
			String locatorName_from = "";
			if (listitem != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitem.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				locatorName_from = locatorFieldKeyNamePair.getName();
			}
			if (locatorFieldvalue != null) {
				M_Locator_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
			}

			// WareHouse
			Object wareHouseFieldvalue = null;
			ListItem wareHouse_listitem = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			int M_Warehouse_ID = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
			if (wareHouse_listitem != null) {
				wareHouseFieldKeyNamePair = (KeyNamePair) wareHouse_listitem.getValue();
				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
			}
			if (wareHouseFieldvalue != null) {
				M_Warehouse_ID = Integer.valueOf(wareHouseFieldvalue + "").intValue();
			}

			MBPartner mBPartner = null;
			if (m_C_BPartner_ID != 0) {
				mBPartner = new MBPartner(ctx, m_C_BPartner_ID, null);
			}
			int priceList_ID = 0;

			boolean isSalesOrderCreated = false;
			BigDecimal TotalQty = Env.ZERO;
			BigDecimal TotalSalesQty = Env.ZERO;

			String productName = "";
			MProduct product1 = null;

			int rmaId = 0;

			try {
				boolean isAtLeastOneSelected = false;
				String description = "";
				String RmaName = "";
				int m_rmatype_id = 0;
				MInOut mInout = null;
				MRMA rma = null;
				String mInoutDocNo_str = "";
				BigDecimal grandTotal = Env.ZERO;
				String m_attributesetInsFromId_str = "";
				String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name");
				BigDecimal salesQty = Env.ZERO;
				int M_Product_ID = 0;
				isCommit = true;
				info = "";

				if (productList != null) {
					trx = null;

					trx = Trx.get(Trx.createTrxName(trxName), true);
					trx.start();

					mInout = new MInOut(Env.getCtx(), ship_C_Order_ID, trx.getTrxName());
					IsSOTrx = mInout.isSOTrx();
					int C_DocType_ID = 0;

					if (IsSOTrx == true) {
						DocType_ID = getDocType("MM Customer Return");
						m_rmatype_id = getRMA_Type("Return");
						C_DocType_ID = getDocType("Customer Return Material");
						RmaName = "Customer Return";
						MovementType = "C+";
					} else {
						DocType_ID = getDocType("MM Vendor Return");
						m_rmatype_id = getRMA_Type("Vendor RMA");
						C_DocType_ID = getDocType("Vendor Return Material");

						RmaName = "Vendor Return";
						MovementType = "V-";
						// IsSOTrx=true;
					}
					int currencyID = mInout.getC_Currency_ID();
					rma = new MRMA(Env.getCtx(), 0, trx.getTrxName());

					if (description != null && (description.equals("null") || description.equals(""))) {
						description = description + "";
					} else {
						description = description + "\n";
					}
					rma.setAD_Org_ID(AD_Org_ID);
					rma.setIsSOTrx(IsSOTrx);
					rma.setName(RmaName);
					rma.setM_InOut_ID(ship_C_Order_ID);
					rma.setC_DocType_ID(C_DocType_ID);
					rma.setSalesRep_ID(mInout.getSalesRep_ID());
					rma.setC_BPartner_ID(mInout.getC_BPartner_ID());
					rma.setDocAction(rma.DOCACTION_Complete);
					rma.setIsApproved(true);
					rma.setC_Currency_ID(currencyID);
					rma.setProcessed(false);
					rma.setM_RMAType_ID(m_rmatype_id);

					rma.set_ValueOfColumn("ReturnDate", (Timestamp) dateField.getValue());
					rma.set_ValueOfColumn("C_Invoice_ID", m_Invoice_ID);

					boolean isSaveSO = rma.save();
					rmaId = rma.get_ID();

					if (!isSaveSO) {
						info = info + " RMA not saved";
						isCommit = false;
					} else {
						isSalesOrderCreated = true;
						rmaId = rma.get_ID();
						mInoutDocNo_str = rma.getDocumentNo();
					}
				}

				int LineNo = 10;
				int createdLine = 0;
				BigDecimal lineNetAmt = Env.ZERO;

				for (int i = 0; i < productList.size() && isCommit != false; i++) {
					if (isSelectionSelected(m_deleteList.get(i))) {
						Vector shipmentlineProductLine = (Vector) productList.get(i);
						MInOutLine mInoutLine = null;
						MRMALineExt rmaLine = null;
						boolean isSave_rmaLine = false;
						int minoutlineID = (Integer) shipmentlineProductLine.get(6);
						rmaLine = new MRMALineExt(rma);
						rmaLine.setM_InOutLine_ID(minoutlineID);
						rmaLine.setAD_Org_ID(AD_Org_ID);
						BigDecimal returnQty = Env.ZERO;
						returnQty = new BigDecimal(((Textbox) shipmentQtyList.get(i)).getValue());
						rmaLine.setQty(returnQty);
						rmaLine.setLine(LineNo);
						rmaLine.setProcessed(false);

						MInOutLine miol = new MInOutLine(Env.getCtx(), minoutlineID, null);
						MOrderLine mol = new MOrderLine(Env.getCtx(), miol.getC_OrderLine_ID(), null);

						rmaLine.setC_Tax_ID(mol.getC_Tax_ID());
						isSave_rmaLine = rmaLine.save();

						if (!isSave_rmaLine) {
							isCommit = false;
							info = info + "\n<font color=red size=3>Error : RMA :" + mInoutDocNo_str
									+ "(Line Not Saved) Not Completed.\n" + "" + "The reason May be:"
									+ Msg.translate(ctx, rma.getProcessMsg()) + "\n Please Contact System Admin\n";
						} else {
							LineNo += 10;
							createdLine += 1;
						}
					}
				}

				// start processes
				System.out.println("WRMA run process 1 start");
				System.out.println("RMAId:" + rmaId);
				boolean isUpdateSO = false;

				if (rmaId > 0 && isCommit != false) {
					m_C_Order_ID = rmaId;

					if (!info.contains("Error")) {
						rma.setDocAction(rma.DOCACTION_Complete);
						boolean isProcessed = false;
						isProcessed = rma.processIt(rma.DOCACTION_Complete);
						// all process
						if (!isProcessed) {
							isCommit = false;
							info = info + "\n<font color=red size=3>Error : RMA :" + mInoutDocNo_str
									+ " Not Saved & Not Completed.\n" + "" + "The reason May be:"
									+ Msg.translate(ctx, rma.getProcessMsg()) + "\n Please Contact System Admin\n";
						} else {
							global_Info = "RMADoc No : : " + mInoutDocNo_str + " has been sent for approval\n";
							String mess = "";
							mess = (String) descriptn.getValue(); // descriptn
							setDescription(mess);
							rma.setDescription(description);
							isUpdateSO = rma.save();
							if (!isUpdateSO) {
								isCommit = false;
								System.out.println("RMA not Updated.");
								info = info + "\n<font color=red size=3>Error : RMA :" + mInoutDocNo_str
										+ " Not Saved & Not Completed.\n" + "" + "The reason May be:"
										+ Msg.translate(ctx, rma.getProcessMsg()) + "\n Please Contact System Admin\n";
							}
						}
					} else {
						System.out.println("Error");
						isSave = false;
						isCommit = false;
					}
				}
				System.out.println("WRMA run process 1 end\n\n\n\n\n\n======================================");

				rmaIdGlobal = rmaId;
				findRma(trx.getTrxName());
				if (rma_productList.size() != 0 && isCommit != false) {
					/// shipment_Save(trx.getTrxName());

					if (isCommit) {
						trx.commit();

						FDialog.info(m_WindowNo, form, " " + global_Info);
						clearAll();
					} else {
						try {
							trx.rollback();
							FDialog.error(m_WindowNo, form, "Rolled Back. " + info);

						} catch (Exception e1) {
							System.out.println("Excep111" + e1.getMessage());
						}
					}
				} else {
					try {
						trx.rollback();
						FDialog.error(m_WindowNo, form, "Rolled Back. " + info);

					} catch (Exception e1) {
						System.out.println("Excep111" + e1.getMessage());
					}
					FDialog.error(m_WindowNo, form, "RMA not saved" + info);
				}
			} catch (Exception ex) {
				isSave = false;
				System.out.println("Excep" + ex.getMessage());
				System.out.println("rmaId::" + rmaId);

				System.out.println("Role backing ");
				try {
					// trx.getConnection().rollback(sp1);
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				FDialog.error(m_WindowNo, form, "Rma not saved" + info);
				System.out.println("Role backed ");

			} finally {
				if (trx != null) {
					trx.close();
					trx = null;
				}
			}
			// isSave=true;
		} catch (Exception e1) {
			e1.printStackTrace();
		}
	}

	private void rMAGross_Save() {

		try {
			// get current timestamp
			Timestamp now = new Timestamp(System.currentTimeMillis());
			// get dated timestamp
			Timestamp DateTrx = (Timestamp) dateField.getValue();
			int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
			// Organization
			Object orgFieldvalue = null;
			orgFieldvalue = orgField.getValue();
			int AD_Org_ID = Integer.valueOf(orgFieldvalue + "").intValue();
			// Locator
			Object locatorFieldvalue = null;
			ListItem listitem = locatorField.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair = null;
			int M_Locator_ID = 0;
			String locatorName_from = "";
			if (listitem != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitem.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				locatorName_from = locatorFieldKeyNamePair.getName();
			}
			if (locatorFieldvalue != null) {
				M_Locator_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
			}

			// WareHouse
			Object wareHouseFieldvalue = null;
			ListItem wareHouse_listitem = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			int M_Warehouse_ID = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
			if (wareHouse_listitem != null) {
				wareHouseFieldKeyNamePair = (KeyNamePair) wareHouse_listitem.getValue();
				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
			}
			if (wareHouseFieldvalue != null) {
				M_Warehouse_ID = Integer.valueOf(wareHouseFieldvalue + "").intValue();
			}

			MBPartner mBPartner = null;
			if (m_C_BPartner_ID != 0) {
				mBPartner = new MBPartner(ctx, m_C_BPartner_ID, null);
			}
			int priceList_ID = 0;

			boolean isSalesOrderCreated = false;
			BigDecimal TotalQty = Env.ZERO;
			BigDecimal TotalSalesQty = Env.ZERO;

			String productName = "";
			MProduct product1 = null;

			int rmaId = 0;
			Savepoint sp1 = null;
			try {
				boolean isAtLeastOneSelected = false;
				String description = "";
				String RmaName = "";
				int m_rmatype_id = 0;
				MInOut mInout = null;
				MRMA rma = null;
				String mInoutDocNo_str = "";
				BigDecimal grandTotal = Env.ZERO;
				String m_attributesetInsFromId_str = "";
				String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name");
				BigDecimal salesQty = Env.ZERO;
				int M_Product_ID = 0;
				isCommit = true;
				info = "";

				if (gross_productList != null) {
					trx = null;

					trx = Trx.get(Trx.createTrxName(trxName), true);
					trx.start();

					int C_DocType_ID = 0;
					/*
					 * int AD_User_ID = Env.getContextAsInt(Env.getCtx(), "#AD_User_ID");
					 * 
					 * if(AD_User_ID == 0) AD_User_ID=1000001;
					 */

					DocType_ID = 1000016;// 1000062;
					m_rmatype_id = getRMA_Type("Gross Return");
					C_DocType_ID = 1000032;// 1000078;
					RmaName = "Customer Gross Return";
					MovementType = "C+";

					rma = new MRMA(Env.getCtx(), 0, trx.getTrxName());

					if (description != null && (description.equals("null") || description.equals(""))) {
						description = description + "";
					} else {
						description = description + "\n";
					}
					rma.setAD_Org_ID(AD_Org_ID);
					rma.setIsSOTrx(true);
					rma.setName(RmaName);
					// rma.setM_InOut_ID(ship_C_Order_ID);
					rma.setC_DocType_ID(C_DocType_ID);
					rma.setSalesRep_ID(AD_User_ID);
					rma.setC_BPartner_ID(m_C_BPartner_ID);
					rma.setDocAction(rma.DOCACTION_Complete);
					rma.setIsApproved(true);
					rma.setC_Currency_ID(322); /// BDT
					rma.setProcessed(false);
					rma.setM_RMAType_ID(m_rmatype_id);

					boolean isSaveSO = rma.save();
					rmaId = rma.get_ID();

					if (!isSaveSO) {
						// System.out.println("RMA not saved");
						info = info + " RMA not saved";
						isCommit = false;
					} else {
						isSalesOrderCreated = true;
						rmaId = rma.get_ID();
						mInoutDocNo_str = rma.getDocumentNo();
					}
				}

				int LineNo = 10;
				int createdLine = 0;
				BigDecimal lineNetAmt = Env.ZERO;

				for (int i = 0; i < gross_productList.size() && isCommit != false; i++) {
					if (isSelectionSelected(m_deleteList.get(i))) {
						MRMALineExt rmaLine = null;
						boolean isSave_rmaLine = false;
						int prodID = (Integer) gross_productList.get(i);
						rmaLine = new MRMALineExt(rma);
						rmaLine.setM_Product_ID(prodID);
						rmaLine.setAD_Org_ID(AD_Org_ID);
						BigDecimal returnQty = Env.ZERO;
						returnQty = new BigDecimal(((Textbox) shipmentQtyList.get(i)).getValue());
						rmaLine.setQty(returnQty);
						rmaLine.setLine(LineNo);
						rmaLine.setAmt(getProdPrice(prodID));
						rmaLine.setProcessed(false);
						isSave_rmaLine = rmaLine.save();

						if (!isSave_rmaLine) {
							isCommit = false;
							info = info + "\n<font color=red size=3>Error : RMA :" + mInoutDocNo_str
									+ "(Line Not Saved) Not Completed.\n" + "" + "The reason May be:"
									+ Msg.translate(ctx, rma.getProcessMsg()) + "\n Please Contact System Admin\n";
						} else {
							LineNo += 10;
							createdLine += 1;
						}
					}
				}

				// start processes
				System.out.println("WRMA run process 1 start");
				System.out.println("RMAId:" + rmaId);
				boolean isUpdateSO = false;

				if (rmaId > 0 && isCommit != false) {
					m_C_Order_ID = rmaId;

					if (!info.contains("Error")) {
						rma.setDocAction(rma.DOCACTION_Complete);
						boolean isProcessed = false;
						isProcessed = rma.processIt(rma.DOCACTION_Complete);
						// all process
						if (!isProcessed) {
							isCommit = false;
							info = info + "\n<font color=red size=3>Error : RMA :" + mInoutDocNo_str
									+ " Not Saved & Not Completed.\n" + "" + "The reason May be:"
									+ Msg.translate(ctx, rma.getProcessMsg()) + "\n Please Contact System Admin\n";
						} else {
							global_Info = "RMADoc No : : " + mInoutDocNo_str + " \n";
							String mess = "";
							mess = (String) descriptn.getValue(); // descriptn
							setDescription(mess);
							rma.setDescription(description);
							isUpdateSO = rma.save();
							if (!isUpdateSO) {
								isCommit = false;
								System.out.println("RMA not Updated.");
								info = info + "\n<font color=red size=3>Error : RMA :" + mInoutDocNo_str
										+ " Not Saved & Not Completed.\n" + "" + "The reason May be:"
										+ Msg.translate(ctx, rma.getProcessMsg()) + "\n Please Contact System Admin\n";
							}
						}
					} else {
						System.out.println("Error");
						isSave = false;
						isCommit = false;
					}
				}
				System.out.println("WRMA run process 1 end\n\n\n\n\n\n======================================");

				rmaIdGlobal = rmaId;
				// trx.getConnection().commit();
				findRma(trx.getTrxName());
				if (rma_productList.size() != 0 && isCommit != false) {
					gross_shipment_Save(trx.getTrxName());

					if (isCommit) {
						// trx.getConnection().commit();
						trx.commit();

						FDialog.info(m_WindowNo, form, " " + global_Info);
						clearAll();
					} else {
						try {
							// trx.getConnection().rollback(sp1);
							trx.rollback();
							FDialog.error(m_WindowNo, form, "Rolled Back. " + info);

						} catch (Exception e1) {
							System.out.println("Excep111" + e1.getMessage());
						}
					}
				} else {
					try {
						trx.rollback();
						FDialog.error(m_WindowNo, form, "Rolled Back. " + info);

					} catch (Exception e1) {
						System.out.println("Excep111" + e1.getMessage());
					}
					FDialog.error(m_WindowNo, form, "RMA not saved" + info);
				}
			} catch (Exception ex) {
				isSave = false;
				System.out.println("Excep" + ex.getMessage());
				System.out.println("rmaId::" + rmaId);

				System.out.println("Role backing ");
				try {
					// trx.getConnection().rollback(sp1);
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				FDialog.error(m_WindowNo, form, "Rma not saved" + info);
				System.out.println("Role backed ");

			} finally {
				if (trx != null) {
					trx.close();
					trx = null;
					sp1 = null;
				}
			}
			// isSave=true;
		} catch (Exception e1) {
			e1.printStackTrace();
		}
	}

	private void clearAll() {

		createMainPanel();
		shipmentQtyList.clear();
		productList.clear();
		gross_productList.clear();
		enterQtyList.clear();
		stripQtyList.clear();
		// prod.clear();
		data.clear();

		bpartnerSearch.setValue(null);
		bpartnerSearchField.setValue(null);
		mInOutSearch.setValue(null);
		confirmPanel.setEnabled("Ok", true);
		descriptn.setValue("");
		salesRepField.setValue(null);

		invoiceField.setValue(null);
		mInOutField.setValue(null);
		mInOutField.removeAllItems();
		// invDateField.setValue(""); //========Added by Shusmita on 2019-11-26

		ship_C_Order_ID = 0;
		m_Invoice_ID = 0;
		m_product_id = 0;

		KeyNamePair[] mInOutFieldKeyNamePair = getShipment();

		for (int i = 0; i < mInOutFieldKeyNamePair.length; i++) {
			mInOutField.appendItem(mInOutFieldKeyNamePair[i].getName(), mInOutFieldKeyNamePair[i]);

		}
	}

	/*
	 * salesOrder_Save
	 * 
	 * @ Rifat -Sysnova Information System Limited
	 */
	String global_Info = "";
	boolean IsSOTrx = false;
	String MovementType = "";

	private void shipment_Save(String trxName) {

		try {
			// get dated timestamp
			Timestamp DateTrx = (Timestamp) dateField.getValue();
			int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
			// Organization
			Object orgFieldvalue = null;
			orgFieldvalue = orgField.getValue();
			int AD_Org_ID = Integer.valueOf(orgFieldvalue + "").intValue();

			MBPartner mBPartner = null;
			if (m_C_BPartner_ID != 0) {
				mBPartner = new MBPartner(ctx, m_C_BPartner_ID, null);
			}
			int priceList_ID = 0;

			boolean isSalesOrderCreated = false;
			BigDecimal TotalQty = Env.ZERO;
			BigDecimal TotalSalesQty = Env.ZERO;

			String productName = "";
			MProduct product1 = null;

			int minoutId = 0;
			Savepoint sp1 = null;

			int warehouse_ID = 0;
			if (M_Locator_ID > 0) {
				MLocator loc = new MLocator(Env.getCtx(), M_Locator_ID, null);
				warehouse_ID = loc.getM_Warehouse_ID();
			}

			try {
				boolean isAtLeastOneSelected = false;
				String description = "";
				MOrder mOrder = null;
				MInOut mInout = null;
				String mInoutDocNo_str = "";
				BigDecimal grandTotal = Env.ZERO;

				MInvoice inv = new MInvoice(Env.getCtx(), m_Invoice_ID, null);
				MOrder ordr = new MOrder(Env.getCtx(), inv.getC_Order_ID(), null);

				String m_attributesetInsFromId_str = "";
				int M_AttributeSetInstance_ID = 0;
				String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name");
				BigDecimal salesQty = Env.ZERO;
				// boolean IsSOTrx=false;
				if (productList != null) {
					mInout = new MInOut(Env.getCtx(), 0, trxName);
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
					mInout.setM_RMA_ID(rmaIdGlobal);
					mInout.setSendEMail(false);

					mInout.setAD_Org_ID(AD_Org_ID);
					mInout.setM_Warehouse_ID(warehouse_ID);// ordr.getM_Warehouse_ID());
					// mInout.setM_Warehouse_ID(ad_warehouse_id);//---Ayesha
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
					// mInout.setUser1_ID(costCenter_ID); //=========Added on 2019-11-20 by Shusmita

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
						global_Info = global_Info + " Receive Doc No : " + mInoutDocNo_str + "\n";

					}
				}
				System.out.println("mSalesOrderId::" + minoutId);
				int LineNo = 10;
				int createdLine = 0;
				BigDecimal lineNetAmt = Env.ZERO;

				for (int i = 0; i < rma_productList.size() && isCommit != false; i++) {
					{

						Vector rmalineProductLine = (Vector) rma_productList.get(i);
						MInOutLine premInoutLine = null;
						MInOutLine mInoutLine = null;
						boolean isSave_mInoutLineLine = false;

						String aaa = String.valueOf(rmalineProductLine.get(0));
						int inout_ID = (Integer.parseInt(aaa));
						premInoutLine = new MInOutLine(Env.getCtx(), inout_ID, trxName);
						// M_Locator_ID=premInoutLine.getM_Locator_ID();
						mInoutLine = new MInOutLine(mInout);
						aaa = String.valueOf(rmalineProductLine.get(1));
						int rmaline_ID = (Integer.parseInt(aaa));
						mInoutLine.setM_RMALine_ID(rmaline_ID);

						mInoutLine.setAD_Org_ID(AD_Org_ID);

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
						// ---ayesha
						// mInoutLine.setM_Locator_ID(premInoutLine.getM_Locator_ID());
						// mInoutLine.setM_Warehouse_ID(premInoutLine.getM_Warehouse_ID());//---ayesha
						mInoutLine.setM_Locator_ID(M_Locator_ID);
						// end

						mInoutLine.setProcessed(false);
						isSave_mInoutLineLine = mInoutLine.save();
						if (!isSave_mInoutLineLine) {
							isCommit = false;
							System.out.println("SO Line not saved yyy");
							info = info + "\n<font color=red size=3>Error : SalesOrder :" + mInoutDocNo_str
									+ "(Line Not Saved) Not Completed.\n" + "" + "The reason May be:"
									+ Msg.translate(ctx, mInout.getProcessMsg()) + "\n Please Contact System Admin\n";
						} else {
							LineNo += 10;
							createdLine += 1;
						}
					}
				}

				// ======================Newly Added=======================
				LineNo = 9000000;

				for (int i = 0; i < product_discount_list.size() && isCommit != false; i++) {

					Vector shipmentlineProductLine = (Vector) product_discount_list.get(i);

					BigDecimal salesQty1 = Env.ZERO;
					int m_prod_ID = (Integer) shipmentlineProductLine.get(0);
					salesQty1 = (BigDecimal) shipmentlineProductLine.get(1);

					MInOutLine premInoutLine = null;
					MInOutLine mInoutLine = null;
					boolean isSave_mInoutLineLine = false;

					mInoutLine = new MInOutLine(mInout);
					mInoutLine.setAD_Org_ID(AD_Org_ID);

					mInoutLine.setM_Product_ID(m_prod_ID);
					MProduct mp = new MProduct(Env.getCtx(), m_prod_ID, trxName);
					mInoutLine.setC_UOM_ID(mp.getC_UOM_ID());
					mInoutLine.setM_AttributeSetInstance_ID(0);

					mInoutLine.setQtyEntered(salesQty1);
					mInoutLine.setMovementQty(salesQty1);
					mInoutLine.setLine(LineNo);
					mInoutLine.setIsInvoiced(false);
					mInoutLine.setIsDescription(false);
					mInoutLine.setM_Locator_ID(M_Locator_ID);
					mInoutLine.setProcessed(false);
					isSave_mInoutLineLine = mInoutLine.save();
					if (!isSave_mInoutLineLine) {
						isCommit = false;
						System.out.println("SO Line not saved yyy");
						info = info + "\n<font color=red size=3>Error : SalesOrder :" + mInoutDocNo_str
								+ "(Line Not Saved) Not Completed.\n" + "" + "The reason May be:"
								+ Msg.translate(ctx, mInout.getProcessMsg()) + "\n Please Contact System Admin\n";
					} else {
						LineNo += 10;
						createdLine += 1;
					}

				}

				// ======================Newly Added=======================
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
							mess = (String) descriptn.getValue();
							setDescription(mess);
							mInout.setDescription(mess);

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
					createInvoice(trxName);
					p_M_InOut_ID = 0;
				}
			} catch (Exception ex) {
				isSave = false;
				isCommit = false;
			}
		} catch (Exception e1) {
			e1.printStackTrace();
			isCommit = false;
		}
	}

	private void gross_shipment_Save(String trxName) {
		try {
			// get dated timestamp
			Timestamp DateTrx = (Timestamp) dateField.getValue();
			int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
			// Organization
			Object orgFieldvalue = null;
			orgFieldvalue = orgField.getValue();
			int AD_Org_ID = Integer.valueOf(orgFieldvalue + "").intValue();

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
				boolean isAtLeastOneSelected = false;
				String description = "";
				MOrder mOrder = null;
				MInOut mInout = null;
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

				// boolean IsSOTrx=false;
				if (gross_productList != null) {
					mInout = new MInOut(Env.getCtx(), 0, trxName);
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
					mInout.setM_RMA_ID(rmaIdGlobal);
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
					mInout.setSalesRep_ID(AD_User_ID);
					// mInout.setUser1_ID(costCenter_ID); //=========Added on 2019-11-20 by Shusmita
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
						global_Info = global_Info + " Receive Doc No : " + mInoutDocNo_str + "\n";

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
						MInOutLine mInoutLine = null;
						boolean isSave_mInoutLineLine = false;

						/*
						 * String aaa= String.valueOf(rmalineProductLine.get(0)); int inout_ID=
						 * (Integer.parseInt(aaa)); premInoutLine=new MInOutLine(Env.getCtx(), inout_ID,
						 * trxName); M_Locator_ID=premInoutLine.getM_Locator_ID();
						 */
						mInoutLine = new MInOutLine(mInout);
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
							mess = (String) descriptn.getValue();
							setDescription(mess);
							mInout.setDescription(mess);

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
					gross_createInvoice(trxName);
					p_M_InOut_ID = 0;
				}
			} catch (Exception ex) {
				isSave = false;
				isCommit = false;
			}
		} catch (Exception e1) {
			e1.printStackTrace();
			isCommit = false;
		}
	}

	/**
	 * Enable/disable OK on selection
	 * 
	 */
	private void enableOK() {
		// Enable OK
		boolean OK = false;
		Object orgFieldValue = orgField.getValue();

		Object locatorFieldvalue = null;
		ListItem listitem = locatorField.getSelectedItem();
		KeyNamePair locatorFieldKeyNamePair = null;
		if (listitem != null) {
			locatorFieldKeyNamePair = (KeyNamePair) listitem.getValue();
			locatorFieldvalue = locatorFieldKeyNamePair.getKey();
		}

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)
				&& (locatorFieldvalue != null && locatorFieldvalue.toString().length() > 0)) {
			OK = true;
		} else {
			OK = false;
		}
		confirmPanel.setEnabled("Ok", OK);
	}

	/**
	 * Enable/disable qty based on selection
	 * 
	 * @param source JCheckBox or JRadioButton
	 */

	private void cmd_selectionShipment(Object source) {

		if (source == typeField) {

			boolean selected = isSelectionSelected(source);

			bpartnerSearchField.setEnabled(selected);
			prodField.setEnabled(selected);
			prodQtyField.setReadWrite(selected);
			prodStripQtyField.setReadWrite(selected);
			salesRepField.setEnabled(selected);

			if (selected) {
				invoiceField.setEnabled(false);
				mInOutField.setEnabled(false);
				bpartnerSearchField.setFocus(true);

			} else {
				invoiceField.setEnabled(true);
				mInOutField.setEnabled(true);
			}
			clearAll();

		}

		if (source == allSelectField) {
			for (int i = 0; i < m_deleteList.size(); i++) {
				boolean selected = isSelectionSelected(source);

				Checkbox cb = (Checkbox) m_deleteList.get(i);
				cb.setSelected(selected);

				Textbox salesQty = (Textbox) shipmentQtyList.get(i);
				salesQty.setEnabled(selected);

			}
		} else {
			for (int i = 0; i < m_deleteList.size(); i++) {
				if (source == m_deleteList.get(i)) {
					boolean selected = isSelectionSelected(source);
					Textbox salesQty = (Textbox) shipmentQtyList.get(i);
					salesQty.setEnabled(selected);
					return;
				}
			}
		}
	}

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
	} // isSelected

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 */
	public void valueChange(ValueChangeEvent e) {

		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object value1 = e.getNewValue();
		if (value != null) {
			if (((String) name).equals("AD_Org_ID")) {
				if (value != "") {
					AD_Org_ID = Integer.parseInt(("" + value));
				} else {
					AD_Org_ID = 0;
				}
				int StatusID = getStatusID();
				if (StatusID != 2) {
					KeyNamePair[] keyNamePair = getWareHouses("" + AD_Org_ID);
					wareHouseField.removeAllItems();
					locatorField.removeAllItems();
					dispose();
					for (int i = 0; i < keyNamePair.length; i++) {
						wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
				}
			}
			if (("" + name).equals("M_Locator_ID")) {
				M_Locator_ID = Integer.parseInt(("" + value));
			}

			if (name.equals("C_BPartner_ID")) {
				bpartnerSearch.setValue(value);
				if (value != null) {
					m_C_BPartner_ID = ((Integer) value).intValue();
					System.out.println(m_C_BPartner_ID);
				}
			}

			if (name.equals("AD_User_ID")) {
				/*
				 * salesRepField.setValue(value); AD_User_ID = ((Integer)value).intValue();
				 * prodField.setFocus(true);
				 */

			}

			if (name.equals("C_Invoice_ID")) {
				// invoiceField.setValue(value);
				mInOutField.removeAllItems();
				ship_C_Order_ID = 0;

				if (value != null) {
					m_Invoice_ID = ((Integer) value).intValue();

					MInvoice inv = new MInvoice(Env.getCtx(), m_Invoice_ID, null);

					if (!inv.getDocStatus().equals("CO") || !inv.getDocStatus().equals("CO")) {
						FDialog.error(m_WindowNo, form, "Error", "Entered Invoice is not completed or closed.");
						invoiceField.setValue(null);
						return;
					}

					/*
					 * if(inv.getC_Order_ID() <= 0) { FDialog.error(m_WindowNo, form, "Error",
					 * "No Order found For this Invoice Number"); invoiceField.setValue(null);
					 * return; }
					 */

					KeyNamePair[] keyNamePair = getShipment();
					int aa = keyNamePair.length;
					if (keyNamePair.length <= 1) {
						FDialog.error(m_WindowNo, form, "Error", "No Shipment found For this Invoice Number");
						invoiceField.setValue(null);
						return;
					}
					mInOutField.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++) {
						mInOutField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}

				} else {
					// bpartnerSearch.setValue(null);
					bpartnerSearchField.setValue(null);
					findShipment(ship_C_Order_ID, Env.ZERO);
				}
			}

			if (name.equals("M_InOut_ID")) {
				// rifat
				mInOutSearch.setValue(value);
				if (value != null) {
					ship_C_Order_ID = ((Integer) value).intValue();
					;
					//
					StringBuffer sql = new StringBuffer("");
					int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
					String sqlExt1 = "";
					// bpartnerSearch.setValue(null);
					bpartnerSearchField.setValue(null);

					sql = new StringBuffer("");
					sql.append("SELECT bp.c_bpartner_id from m_inout CO "
							+ "INNER JOIN c_bpartner bp ON (bp.c_bpartner_id=CO.c_bpartner_id)" + "where m_inout_ID="
							+ ship_C_Order_ID);

					System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
					log.fine("InvSQL=" + sql.toString());
					Boolean conf = false;
					try {
						PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
						ResultSet rs = pstmt.executeQuery();
						while (rs.next()) {
							conf = true;
							m_C_BPartner_ID = rs.getInt(1);
							value = rs.getObject(1);
							// bpartnerSearch.setValue(value);

							MBPartner bp = new MBPartner(Env.getCtx(), m_C_BPartner_ID, null);
							bpartnerSearchField.setValue(bp.getValue() + "-" + bp.getName());

						}
						if (conf == false) {
							FDialog.error(m_WindowNo, form, "Error", "BP not found For this Document Number");
						}

						rs.close();
						pstmt.close();
					} catch (SQLException ex) {
						log.log(Level.SEVERE, sql.toString(), ex);
					}
					if (conf == true) {
						findShipment(ship_C_Order_ID, Env.ZERO);
					}
				} else {
					// bpartnerSearch.setValue(null);
					bpartnerSearchField.setValue(null);
				}
				// productfrightAmt.setValue(0.00);
			}
			if (name.equals("productQty")) {
				prodQtyField.setValue(value);
				if (value != null) {
					BigDecimal qty = (BigDecimal) value;

					if (qty.compareTo(Env.ZERO) <= 0) {
						FDialog.error(m_WindowNo, form, "Error", "Qty must be greater than ZERO.");
						return;
					}

					if (gross_productList != null && gross_productList.size() > 0)
						shipmentproductDisplay1(qty);
					else
						findShipment(ship_C_Order_ID, qty);

					prodQtyField.setValue(null);
					prodField.setValue(null);
					prodPriceField.setValue(null);
					prodField.setFocus(true);

				} else {
					// bpartnerSearch.setValue(null);
					prodQtyField.setValue(null);
				}
				// productfrightAmt.setValue(0.00);
			}

			if (name.equals("prodStripQtyField")) {
				prodStripQtyField.setValue(value);
				if (value != null) {
					BigDecimal qty = (BigDecimal) value;

					if (m_M_Product_ID > 0) {
						MProduct mp = new MProduct(Env.getCtx(), m_M_Product_ID, null);
						/*
						 * if(mp.getstrip_qty() != null && mp.getstrip_qty().compareTo(Env.ZERO) > 0)
						 * qty=qty.multiply(Env.ONE.divide(mp.getstrip_qty(),2,BigDecimal.ROUND_HALF_UP)
						 * ); else{ FDialog.error(m_WindowNo, form, "Error",
						 * "Product Strip Qty Not Found"); return; }
						 */
					}

					if (qty.compareTo(Env.ZERO) <= 0) {
						FDialog.error(m_WindowNo, form, "Error", "Strip Qty must be greater than ZERO.");
						return;
					}

					if (gross_productList != null && gross_productList.size() > 0)
						shipmentproductDisplay1(qty);
					else
						findShipment(ship_C_Order_ID, qty);

					prodQtyField.setValue(null);
					prodField.setValue(null);
					prodPriceField.setValue(null);
					prodField.setFocus(true);
					prodStripQtyField.setValue(null);

				} else {
					// bpartnerSearch.setValue(null);
					prodQtyField.setValue(null);
				}
				// productfrightAmt.setValue(0.00);
			}

		}
	} // vetoableChange
	/*
	 * Display Grand total
	 * 
	 */

	private GridWindow m_mWindow = null;

	private Boolean controlPB = true;
	/**************************************************************************
	 * for find product all info
	 * 
	 * @param AD_Org_ID
	 * @param M_Locator_ID
	 * @return
	 */
	// productList=this.getProductListWithOutAttribute(AD_Org_ID,M_Locator_ID);
	int pid = 0;
	String uomp;
	String ppname = "";
	String pval = "";
	BigDecimal dbListprice = Env.ZERO;
	BigDecimal dbLimitprice = Env.ZERO;
	BigDecimal dbodrqty = Env.ZERO;
	BigDecimal EtrAmtprice = Env.ZERO;
	BigDecimal pavlqty = Env.ZERO;
	BigDecimal odrqty = Env.ONE;
	BigDecimal alreadyShipqty = Env.ONE;
	BigDecimal totamt = Env.ZERO;
	BigDecimal Allproducttot = Env.ZERO;
	BigDecimal qty = Env.ZERO;
	BigDecimal amt = Env.ZERO;
	// ArrayList prod=new ArrayList();
	int ArrayProdCount = 0;
	ArrayList data = new ArrayList();

	BigDecimal totPrice = Env.ZERO;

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
	private String isPeriodOpen() throws Exception {
		String isPeriodOpen = "";
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}

	/*
	 * 
	 */
	public int getStatusID() {
		return statusID;
	}

	/*
	 * 
	 */
	public void setStatusID(int status_id) {
		statusID = status_id;
	}

	/*
	 *
	 */
	public int getOrgID() {
		return orgID;
	}

	/*
	 * 
	 */
	public void setOrgID(int org_id) {
		orgID = org_id;
	}

	public void printShipment() {

	}

	/*
	 * Get description
	 */
	public String getDescription() {
		return description;
	}

	/*
	 * set description
	 */
	public void setDescription(String desc) {
		description = desc;
	}

	/*
	 * 
	 * Print the rma
	 */
	public void printRMA() {
		if (m_C_Order_ID != 0) {
			ReportCtl.startDocumentPrint(ReportEngine.ORDER, m_C_Order_ID, false);
		}
	}

	private int getDocType(String name) {
		int type_ID = 0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		Boolean firstTaxID = true;
		String sql = "";
		try {
			sql = ("select c_doctype_ID,name from c_doctype " + " where AD_Client_ID=" + AD_Client_ID
					+ " AND isActive='Y' AND lower(name) = '" + name.toLowerCase() + "'");
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				type_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return type_ID;
	}

	// ====by ayesha available qty
	private BigDecimal getQtyOnHand(int M_Product_ID, int M_Locator_ID, int M_AttributeSetInstance_ID, String trxName) {
		StringBuilder sql = new StringBuilder();
		sql.append(" SELECT SUM(QtyOnHand) FROM M_StorageOnHand oh"
				+ " JOIN M_Locator loc ON (oh.M_Locator_ID=loc.M_Locator_ID)").append(" WHERE oh.M_Product_ID=?")
				.append(" AND loc.M_Locator_ID=? ");

		ArrayList<Object> params = new ArrayList<Object>();
		params.add(M_Product_ID);
		params.add(M_Locator_ID);

		// With ASI
		if (M_AttributeSetInstance_ID != 0) {
			sql.append(" AND oh.M_AttributeSetInstance_ID=?");
			params.add(M_AttributeSetInstance_ID);
		}

		BigDecimal qty = DB.getSQLValueBD(trxName, sql.toString(), params);
		if (qty == null)
			qty = Env.ZERO;

		return qty;
	}
}