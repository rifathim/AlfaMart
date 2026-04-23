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
 * WProductConversion 
 * @author	Ayesha Siddika Suchi
 * @date	May 30 , 2024
*/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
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
import org.adempiere.webui.editor.WDateEditor;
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
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MRole;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.model.MInvoiceExt;
import org.sysnova.model.VATMushakNoGenerate;
import org.sysnova.model.X_T_VDS;
import org.sysnova.model.X_T_VDSLine;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;

public class WVDSApproval extends CustomViewFormFactory
		implements IFormController, EventListener<Event>, ValueChangeListener {

	private static final long serialVersionUID = 1L;
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WVDSApproval.class);

	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();
	String versionNo = "v 1.3.3 2011/02/06"; // 06 Feb 11 12:30 PM

	/** Optional Transaction */
	private String m_trxName = null;
	Properties ctx = Env.getCtx();
	Trx trx = null;
	private String info = "";
	String trxName = "WProductConversion"; // 18 Nov 09
	int statusID = 0; // 17 june 09
	boolean isSave = false; // 12 July 09
	boolean isEntered = false; // 29 July 09
	String errorMsg = "";

	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();

	private Groupbox grpSelectProd = new Groupbox();

	Panel HeaderPanel = new Panel();
	Grid entryPanelLayout = new Grid();
	Rows productRows1 = entryPanelLayout.newRows();
	Row productColRow1 = null;

	Panel productListPanel = new Panel();
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow = null;

	Grid summaryLayout = new Grid();
	Rows summaryRows = summaryLayout.newRows();
	Row summaryRow = null;
	private HashMap summaryMap = new HashMap();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

	private Label orgLabel = new Label();
	private WTableDirEditor orgField;
	private int AD_Org_ID = 0;

	private Label wareHouseLabel = new Label();
	private Listbox wareHouseField = new Listbox();
	private int ad_warehouse_id = 0;

	private Label datefromLabel = new Label();
	private WDateEditor datefromField = new WDateEditor();

	private Label dateToLabel = new Label();
	private WDateEditor dateToField = new WDateEditor();

	private Label descLabel = new Label();
	private Textbox desc;

	private ArrayList productList = new ArrayList();
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	private ArrayList<Textbox> m_MovQtyList = new ArrayList<Textbox>();
	///////////////////////////////////////////////////////////
	Timestamp dateFrom = null;
	Timestamp dateTo = null;
	SimpleDateFormat formatter11 = new SimpleDateFormat("yyyy/MM/dd");
	private ArrayList orderLabelList = new ArrayList();
	///////////////////////////////////////////////////////////

	public WVDSApproval() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createSelectionPanel();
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

		if (m_selectionList != null)
			m_selectionList.clear();

		if (m_productList != null)
			m_productList.clear();

		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();

		m_AvlQtyList.clear();
		m_attributesetInsFromList.clear();
		m_MovQtyList.clear();
		summaryMap.clear();
		productList.clear();

	} // dispose

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		// Date set to Login Date
		// datefromField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());

		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		orgLabel.setValue("BIN"); // 17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		datefromLabel.setText(Msg.getMsg(Env.getCtx(), "DateFrom"));
		dateToLabel.setText(Msg.getMsg(Env.getCtx(), "DateTo"));
		wareHouseLabel.setValue("Branch");
		Caption caption = new Caption("Location Selection"); // 01 Aug 09

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.appendChild(parameterLayout);

		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#F0F8FF");

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 3);
		orgField.setValue("" + AD_Org_ID);

		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("" + AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel, 1);
		row1.appendCellChild(wareHouseField, 2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		row1.appendCellChild(datefromLabel, 1);
		row1.appendCellChild(datefromField.getComponent(), 2);
		datefromField.addValueChangeListener(this);

		row1.appendCellChild(dateToLabel, 1);
		row1.appendCellChild(dateToField.getComponent(), 2);
		dateToField.addValueChangeListener(this);

		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");

		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();
		row1 = rows.newRow();
		row1.setStyle("background-color:#F0F8FF");

		// Description
		descLabel.setValue("Description");
		desc = new Textbox();
		desc.setValue("");
		desc.setMultiline(true);
		row1.appendCellChild(descLabel, 1);
		desc.setStyle("width:100%;left:0%");
		parameterLayout2.setVisible(true);
		row1.appendCellChild(desc, 12);

		grpSelectionPanel.appendChild(caption);
		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);

		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		ZKUpdateUtil.setWidth(wareHouseField, "100%");

		orgLabel.setStyle("font-weight:bold");
		wareHouseLabel.setStyle("font-weight:bold");
		datefromLabel.setStyle("font-weight:bold");
		dateToLabel.setStyle("font-weight:bold");
		descLabel.setStyle("font-weight:bold");

	} // createSelectionPanel

	/**
	 * Get Array of getWareHouses
	 * 
	 * @return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId) {
		String sql = "" + "SELECT M_Warehouse_ID,name FROM  M_Warehouse WHERE  AD_Org_ID=" + orgId
				+ " and isActive ='Y' ORDER BY name";
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */
	private void createMainPanel() {
		// log.config(": " + m_product);
		// System.out.println("createmainpanel()");
		form.getChildren().clear();

		m_selectionList.clear();
		m_productList.clear();
		m_AvlQtyList.clear();
		m_attributesetInsFromList.clear();
		m_MovQtyList.clear();
		summaryMap.clear();
		orderLabelList.clear();
		productList.clear();

		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(confirmPanel);
		form.setBorder("normal");

		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Products In Location"));
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);

		grpSelectionPanel.setStyle("background-color: #f0eeff");
		grpSelectProd.setStyle("background-color: #f0eeff; height:65%;position:absolute;width:100%;overflow: auto;");
		confirmPanel.setStyle("background-color: #f0eeff; height:5%;top:93%;left:80%;position:absolute");

		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0) {
				addProductLines();
				confirmPanel.setEnabled("Ok", true);
			} else {
				confirmPanel.setEnabled("Ok", true);
			}
		} else {
			confirmPanel.setEnabled("Ok", true);
		}
	} // createMainPanel

	public void addProductLines() {

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}

		if (productListPanel != null) {
			productListPanel.getChildren().clear();
		}

		if (summaryRow != null) {
			summaryRow.getChildren().clear();
		}

		if (summaryRows != null) {
			summaryRows.getChildren().clear();
		}

		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}
		if (productColRow1 != null) {
			productColRow1.getChildren().clear();
		}

		productList = this.getInvoiceData(AD_Org_ID);

		if (productList != null && productList.size() > 0) {
			productColRow1 = productRows1.newRow();
			productColRow1.setStyle(
					"background-color: #c6efeb;color:#800000; font-weight:bold;height:20px;border-bottom:none");

			Label t = new Label("Select");
			productColRow1.appendCellChild(t, 1);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Invoice No");
			productColRow1.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Mushak No");
			productColRow1.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Business Partner");
			productColRow1.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Document Type");
			productColRow1.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Invoice Date");
			productColRow1.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Grand Total");
			productColRow1.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("VDS Amount");
			productColRow1.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			// ========for extra panel
			HeaderPanel.appendChild(entryPanelLayout);
			HeaderPanel.setStyle("height:32px;width:99.5%;");
			grpSelectProd.appendChild(HeaderPanel);
			// end

			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:90%; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);

			BigDecimal total_AvlQty = Env.ZERO;
			for (int i = 0; i < productList.size(); i++) {
				Vector productLine = (Vector) productList.get(i);
				addDisplay(productLine, i);

			}
		}
	} // addBOMLines

	private void addDisplay(Vector productLine, int i) {
		int inv_ID = (Integer) productLine.get(0);
		WNumberEditor vdsAmtField = (WNumberEditor) productLine.get(1);
		// BigDecimal vdsAmt = (BigDecimal) vdsAmtField.getValue();

		MInvoiceExt inv = new MInvoiceExt(Env.getCtx(), inv_ID, null);

		productRow = productRows.newRow();
		if (i % 2 == 0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");

		// select
		boolean selected = true;
		String title = "";
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1);

		Label t = new Label("" + inv.getDocumentNo());
		productRow.appendCellChild(t, 2);
		/*
		 * t.addEventListener(Events.ON_CLICK, this); t.
		 * setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color:blue"
		 * ); orderLabelList.add(t);
		 */

		t = new Label("" + inv.getChallanNo());
		productRow.appendCellChild(t, 2);
		t.addEventListener(Events.ON_CLICK, this);
		t.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color:blue");
		orderLabelList.add(t);

		t = new Label("" + inv.getC_BPartner().getValue() + "_" + inv.getC_BPartner().getName());
		productRow.appendCellChild(t, 2);

		t = new Label("" + inv.getC_DocType().getName());
		productRow.appendCellChild(t, 2);

		t = new Label("" + formatter11.format(inv.getDateInvoiced()));
		productRow.appendCellChild(t, 2);

		t = new Label("" + inv.getGrandTotal());
		productRow.appendCellChild(t, 2);
		t.setStyle("text-align:right;");

		productRow.appendCellChild(vdsAmtField.getComponent(), 2);
		vdsAmtField.setReadWrite(false);

	}

	private ArrayList getInvoiceData(int AD_Org_ID) {

		ArrayList data = new ArrayList();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String extq = "";
		if (ad_warehouse_id > 0) {
			extq = extq + " and exists( select 1 from c_invoice ci where ci.c_invoice_ID = ti2.c_invoice_id "
					+ " and ci.m_warehouse_id = " + ad_warehouse_id + " )";
		}
		if (dateFrom != null && dateTo != null) {
			extq = extq + " and exists( select 1 from c_invoice ci where ci.c_invoice_ID = ti2.c_invoice_id "
					+ " and  ci.dateAcct::date between '"+dateFrom+"'::date and '"+dateTo+"'::date "
					+ " )";
		}

		// VDS amount need to calculate depending on adjustment of KFG of Billing
		// (Credit Memo)
		String sql = " select	ti2.c_invoice_id , sum(coalesce (ti2.vdsamt,0)) vdsamt " + " from T_PaymentInovice ti "
				+ "	join T_PaymentInoviceLine ti2 on (ti2.T_PaymentInovice_id = ti.T_PaymentInovice_id) "
				+ " where  ti.docstatus ='CO' and ti2.isactive ='Y' " + " and coalesce (ti2.vdsamt,0) > 0 " + extq
				+" and not exists (select 1 from T_VDSLine vdsl where  vdsl.c_invoice_id = ti2.c_invoice_id) "
				+ " group by ti2.c_invoice_id " + "  " + " ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			int count = 0;
			while (rs.next()) {

				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1)); // c_invoice_id 0
				WNumberEditor vdsAmtField = new WNumberEditor();
				vdsAmtField.setValue(rs.getBigDecimal(2));
				line.add(vdsAmtField); // vdsamtfield 1
				data.add(line);
				count++;
				if (count == 300)
					break;
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return data;
	}

	/**
	 * Add ProductLine to this. Calls addProductLines if added product
	 * 
	 * @param i
	 * 
	 * @param Vector ProductLine
	 * 
	 */
	private void addProductLine(Vector productLine, int i) {

		int productId = 0;
		String attributesetInstanceFrom = "";
		String availableQty = "";
		String attributesetInstanceFromId = "";
		KeyNamePair pp = (KeyNamePair) productLine.get(1);
		productId = pp.getKey();
		MProduct product = new MProduct(Env.getCtx(), productId, null);

		attributesetInstanceFrom = (String) productLine.get(2);
		availableQty = (String) productLine.get(3);
		attributesetInstanceFromId = (String) productLine.get(4);

		MAttributeSet mAttributeSet = product.getAttributeSet();

		if (product == null)
			return;

		addDisplay(product, attributesetInstanceFrom, attributesetInstanceFromId, availableQty, null, i);
	} // addProductLine

	/**
	 * Add Line to Display
	 * 
	 * @param i
	 * 
	 * @param parentM_Product_ID parent product
	 * @param M_Product_ID       product
	 * @param bomType            bom type
	 * @param name               name
	 * @param lineQty            qty
	 */

	private void addDisplay(MProduct product, String attributesetInstanceFrom, String attributesetInstanceFromId,
			String availableQty, MAttributeInstance mAttributeInstance, int i) {

		productRow = productRows.newRow();
		if (i % 2 == 0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");

		// select
		boolean selected = true;
		String title = "";
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1);

		// Add to List & display
		int M_Product_ID = product.get_ID();
		String productName = product.getName();
		m_productList.add(new Integer(M_Product_ID));

		Label label = new Label(product.getValue());
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label, 2);

		// add product Name
		label = new Label(product.getName());
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label, 4);

		Label label1 = new Label(product.getUOMSymbol());
		productRow.appendCellChild(label1, 2);

		Label labelAttributesetInstanceFrom = new Label(attributesetInstanceFrom);
		productRow.appendCellChild(labelAttributesetInstanceFrom, 3);
		labelAttributesetInstanceFrom.setTooltiptext("" + attributesetInstanceFromId); // 20 Apr 10
		m_attributesetInsFromList.add(attributesetInstanceFromId);

		Label labelAvailableQty = new Label(availableQty);
		productRow.appendCellChild(labelAvailableQty, 2);
		m_AvlQtyList.add(availableQty);

		// add mov qty
		Textbox movQty = new Textbox();
		movQty.setValue("0");
		movQty.setWidth("70px");
		movQty.setEnabled(selected);
		productRow.appendCellChild(movQty, 2);
		m_MovQtyList.add(movQty);

		BigDecimal a = new BigDecimal(availableQty);
		if (a.signum() != 1) {
			cb.setEnabled(false);
			movQty.setEnabled(false);
		}

		// 14 Oct 09
		Vector v = new Vector();
		BigDecimal sumQty = Env.ZERO;
		BigDecimal qty2 = new BigDecimal(availableQty);
		if (summaryMap.containsKey("" + M_Product_ID)) {
			v = (Vector) summaryMap.get("" + M_Product_ID);
			BigDecimal qty1 = Env.ZERO;
			qty1 = (BigDecimal) v.get(1);
			sumQty = qty1.add(qty2);
			v.set(1, sumQty);
		} else {
			sumQty = qty2;
			v.add(0, product.getValue());
			v.add(1, sumQty);
			summaryMap.put("" + M_Product_ID, v);
		}
	} // addDisplay

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();
		Object orgFieldValue = orgField.getValue();

		if (source instanceof Checkbox) {
			cmd_selection(source);
			enableOK();
		} else if (source == wareHouseField) {
			ad_warehouse_id = 0;
			ListItem listitemWareHouse = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;
			if (listitemWareHouse != null) {
				wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
				ad_warehouse_id = Integer.valueOf(wareHouseFieldvalue + "").intValue();
			}

			createMainPanel();
			enableOK();
		} else if (source instanceof Label) {

			int loc = orderLabelList.indexOf(source);

			Vector line = (Vector) productList.get(loc);
			int inv_ID = (Integer) line.get(0);

			if (!isSelectionSelected(m_selectionList.get(loc))) {
				// FDialog.error(m_WindowNo, form, "FillMandatory", " Order Not Selected ");
				// return;
			}

			if (inv_ID > 0) {

				WInvoiceLineList ss = new WInvoiceLineList(m_WindowNo, inv_ID, null);
				ss.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

					@Override
					public void onEvent(Event event) throws Exception {

					}
				});
			}
		}
		// OK
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			if (isEntered) {
				return;
			} else {
				isEntered = true;
			}
			isCheck();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else {
			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				createMainPanel();
				enableOK();
			}
		}
	} // actionPerformed

	private void isCheck() {

		try {

			String isPeriodOpen = isPeriodOpen();
			if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
				isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				isEntered = false;
				return;
			}

			String givenMovementList_msg = "<b><font size=1>Confirm VDS Amount.</font></b>";
			givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>" + "<tr>"
					+ "<td BGCOLOR='#C0C0C0'><font size=1>Invoice No</font></td>"
					+ "<td BGCOLOR='#87AFC7'><font size=1>Mushak No</font></td>"
					+ "<td BGCOLOR='#33ccff'><font size=1>VDS Amount</font></td>" + "</tr>";

			boolean isAtLeastOneSelected = false;
			Vector productLine = null;
			int inv_ID = 0;
			WNumberEditor vdsAmtField = null;
			BigDecimal vdsAmt = Env.ZERO;

			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					isAtLeastOneSelected = true;

					productLine = (Vector) productList.get(i);
					inv_ID = (Integer) productLine.get(0);
					vdsAmtField = (WNumberEditor) productLine.get(1);
					vdsAmt = (BigDecimal) vdsAmtField.getValue();

					MInvoiceExt inv = new MInvoiceExt(Env.getCtx(), inv_ID, null);

					givenMovementList_msg = givenMovementList_msg + "" + "<tr>" + "<td><font size=-2>"
							+ inv.getDocumentNo() + "</font></td>" + "<td><font size=-2>" + inv.getChallanNo()
							+ "</font></td>" + "<td><font size=-2>" + vdsAmt + "</font></td>" + "</tr>";
				}
			}
			// if no row selected
			if (!isAtLeastOneSelected) {
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
				isEntered = false;// 29 July 09
				return;
			}

			givenMovementList_msg = givenMovementList_msg + "</table>";
			givenMovementList_msg = givenMovementList_msg + "<table>";

			try {
				FDialog.ask(m_WindowNo, form, givenMovementList_msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							try {
								if (!isSave) {
									cmd_save();

									if (isSave) {
										if (info != null && !info.equals("")) {
											FDialog.info(m_WindowNo, form, info);
										}
									} else {
										if (info != null && !info.equals("")) {
											FDialog.error(m_WindowNo, form, "Rollbacked:", errorMsg + info);
											info = "";
										}
									}
									///
									try {
										SessionManager.getAppDesktop().closeActiveWindow();
									} catch (Exception e3) {
										errorMsg = e3.getMessage();
										System.out.println("Active Desktop closing exception e3:::" + e3.getMessage());
									}
								} else {
									info = "Record Already Saved.";
									FDialog.info(m_WindowNo, form, info);
								}
								isEntered = false;// 29 July 09

							} catch (Exception e) {
								// TODO: handle exception
							}
						} else {
							isEntered = false;// 29 July 09
							return;
						}

					}
				});
			} catch (Exception e2) {
				// TODO: handle exception
			}
		} catch (Exception e1) {
			// e1.printStackTrace();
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

		if (orgFieldValue != null && orgFieldValue.toString().length() > 0) {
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

	private void cmd_selection(Object source) {
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (source == m_selectionList.get(i)) {
				boolean selected = isSelectionSelected(source);

				return;
			}
		}
		log.log(Level.SEVERE, "not found - " + source);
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
		else
			log.log(Level.SEVERE, "Not valid - " + source);

		return retValue;
	} // isSelected

	/**************************************************************************
	 * Save Selection
	 * 
	 * @return true if saved
	 * @throws Exception
	 */

	// private boolean isSave=false;
	private void cmd_save() throws Exception {
		save_Move();
		// return isSave;
	} // cmd_save

	private void save_Move() throws Exception {

		Timestamp now = new Timestamp(System.currentTimeMillis());
		// 20 Aug 09
		boolean isAtLeastOneSelected = false;
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				isAtLeastOneSelected = true;

			}
		}
		// if no row selected
		if (!isAtLeastOneSelected) {
			FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
			return;
		}

		// Description
		boolean isCommit = true;

		String sql = "select C_Doctype_ID from C_Doctype where AD_Client_ID = " + Env.getAD_Client_ID(Env.getCtx())
				+ " and name = 'VDS Purchase' ";
		int C_Doctype_ID = DB.getSQLValue(null, sql);

		// start saving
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
				FDialog.info(m_WindowNo, form, info + "<br>" + "Data Not Save");
				return;
			}

			if (trx.isActive()) {
				VATMushakNoGenerate vatDocNo = new VATMushakNoGenerate();
				Vector productLine = null;
				int inv_ID = 0;
				WNumberEditor vdsAmtField = null;
				BigDecimal vdsAmt = Env.ZERO;

				// header
				X_T_VDS vdsHead = new X_T_VDS(Env.getCtx(), 0, get_TrxName());
				vdsHead.setAD_Org_ID(AD_Org_ID);
				vdsHead.setC_DocType_ID(C_Doctype_ID);
				vdsHead.setDateAcct(now);
				vdsHead.setIsSOTrx(false);
				//vatDocNo.setMushakNoBINWise(vdsHead);
				if (!vdsHead.save()) {
					isCommit = false;
					info = info + " VDS not saved.";
				}

				BigDecimal totalAmt = Env.ZERO;
				for (int i = 0; i < m_selectionList.size() && isCommit; i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						isAtLeastOneSelected = true;

						productLine = (Vector) productList.get(i);
						inv_ID = (Integer) productLine.get(0);
						vdsAmtField = (WNumberEditor) productLine.get(1);
						vdsAmt = (BigDecimal) vdsAmtField.getValue();

						MInvoiceExt inv = new MInvoiceExt(Env.getCtx(), inv_ID, null);
						X_T_VDSLine vdsline = new X_T_VDSLine(Env.getCtx(), 0, get_TrxName());
						vdsline.setT_VDS_ID(vdsHead.get_ID());
						vdsline.setC_Invoice_ID(inv_ID);
						vdsline.setPayAmt(vdsAmt);
						if (!vdsline.save()) {
							isCommit = false;
							info = info + " VDS Line not saved.";
						}else {
							totalAmt = totalAmt.add(vdsAmt);
						}
					}
				}

				
				if(isCommit) {
					vatDocNo.setMushakNoBINWise(vdsHead);
					vdsHead.setProcessed(true);
					vdsHead.setTotalAmt(totalAmt);
					if (!vdsHead.save()) {
						isCommit = false;
						info = info + " VDS not saved.";
					}
				}
				// commit.........
				if (isCommit) {
					trx.commit();
					isSave = true;
					info = info + " VDS Approval - "+vdsHead.getMushakNo();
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
				errorMsg = e1.getMessage();
				info = info + "<br><font color=red>Error: " + e1.getMessage() + "</font>";
			}
			System.out.println("Transaction has rollbacked");
			info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
		} finally {
			if (trx != null)
				trx.close();
			trx = null;
		}

	}

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 */
	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();

		if (name.equals("Date")) {
			dateFrom = (Timestamp) datefromField.getValue();
			dateTo = (Timestamp) dateToField.getValue();

			createMainPanel();
			enableOK();
		}

		if (name.equals("M_Product_ID")) {

		}

		if (((String) name).equals("AD_Org_ID")) {
			AD_Org_ID = 0;
			if (value != null) {
				AD_Org_ID = Integer.parseInt(("" + value));
			}
			ad_warehouse_id = 0;
			KeyNamePair[] keyNamePair = getWareHouses("" + AD_Org_ID);
			wareHouseField.removeAllItems();
			for (int i = 0; i < keyNamePair.length; i++) {
				wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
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
	 * @author Muntasim
	 * @date 23 May 09
	 */
	private String isPeriodOpen() throws Exception {
		// Muntasim 20 May
		String isPeriodOpen = "";
		Timestamp DateTrx = new Timestamp(System.currentTimeMillis()); // (Timestamp) datefromField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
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

	/*
	 * 19 Aug 09 get all products with attribute set instance id and qty with zeros
	 */

	public ArrayList getProductList1(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");

		sql.append("SELECT" +
		// -- Product
				" s.M_Product_ID,p.Value,p.Name," + // 1,2,3
				// -- Locator
				" s.M_Locator_ID, " + // 4
				// -- Storage
				" (coalesce(s.qtyonhand ,0)) AS QtyAvailable," + // 5 19 Nov 09
				// -- Instance
				" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description" + // 6,7,8
				" FROM M_StorageOnhand s" + " INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"
				+ " JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
				+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+ " WHERE " + "s.AD_Org_ID=" + AD_Org_ID + " AND s.M_Locator_ID=" + M_Locator_ID
				+ " AND s.AD_Client_ID=" + AD_Client_ID + " and s.M_AttributeSetInstance_ID > 0 " + " order by p.Value"
				+ "");

		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(rs.getString(8)); // 2-attrib from //=================line2[attrib set from]
				line.add(rs.getString(5)); // 3-Qty available //================line3[available qty]
				line.add(rs.getString(6)); // =================line4[attrib set from id]
				data.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return data;
	}

	/*
	 * 19 Aug 09
	 * 
	 */
	private String isAvailableCurrentProducts() throws Exception {
		HashMap hm = new HashMap();
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
				MProduct product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
				String productName = product1.getValue();
				String m_attributesetInsFromId_str = (String) m_attributesetInsFromList.get(i);
				int m_attributesetInsFromId = Integer.parseInt(m_attributesetInsFromId_str);
				BigDecimal birdQty = Env.ZERO;
				String m_AvlQty_str = (String) m_AvlQtyList.get(i);
				BigDecimal m_AvlQty = m_AvlQty = new BigDecimal(m_AvlQty_str);
				birdQty = m_AvlQty;
				String key = M_Product_ID1 + "-" + m_attributesetInsFromId;
				hm.put(key, birdQty);
			}
		}

		String shortage_msg = "";
		int productId = 0;
		String attributesetInstanceFrom = "";
		String availableQty_str = "";
		String attributesetInstanceFromId = "";
		BigDecimal availableQty = Env.ZERO;
		ArrayList productList = this.getProductList1(AD_Org_ID, ad_warehouse_id);
		for (int i = 0; i < productList.size(); i++) {
			Vector productLine = (Vector) productList.get(i);
			String key1 = "";
			for (int k = 0; k < productLine.size(); k++) {
				KeyNamePair pp = (KeyNamePair) productLine.get(1);
				productId = pp.getKey();
				attributesetInstanceFromId = (String) productLine.get(4);
				availableQty_str = (String) productLine.get(3);
				availableQty = new BigDecimal(availableQty_str);
				key1 = productId + "-" + attributesetInstanceFromId;
			}
			if (hm.containsKey(key1)) {
				BigDecimal availableQty1 = (BigDecimal) hm.get(key1);
				if (availableQty.compareTo(availableQty1) < 0) {
					shortage_msg = "<font color='red'>Insufficient inventory,Can not continue.<br>Please Try Later.</font>";
					break;
				}
			}
		}
		return shortage_msg;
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

	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * 
	 * @return
	 */
	public ADForm getForm() {
		return form;
	}
}
