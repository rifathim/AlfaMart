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
import java.sql.Time;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.adempiere.util.Callback;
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
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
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
import org.sysnova.model.MProductExt;
import org.sysnova.model.X_T_HSCode;
import org.sysnova.model.X_T_IOC;
import org.sysnova.model.X_T_IOCLine;
import org.sysnova.model.MProductExt;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;

public class WIOC extends CustomViewFormFactory implements IFormController, EventListener<Event>, ValueChangeListener {

	private static final long serialVersionUID = 1L;
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WIOC.class);

	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();
	String versionNo = "v1 05 nov 2024";

	/** Optional Transaction */
	private String m_trxName = null;
	Properties ctx = Env.getCtx();
	Trx trx = null;
	private String info = "";
	String trxName = "WIOC";
	boolean isSave = false;
	boolean isEntered = false;
	String errorMsg = "";
	///////////////////////////////////////////////////////////
	// panel 1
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

	private Groupbox grpSelectProd2 = new Groupbox();
	Panel productListPanel2 = new Panel();
	Grid productLayout2 = new Grid();
	Rows productRows2 = productLayout2.newRows();
	Row productRow2 = null;

	Panel HeaderPanel2 = new Panel();
	Grid entryPanelLayout2 = new Grid();
	Rows productRows3 = entryPanelLayout2.newRows();
	Row productColRow3 = null;

	private Groupbox grpSelectProd3 = new Groupbox();
	Panel productListPanel4 = new Panel();
	Grid productLayout4 = new Grid();
	Rows productRows4 = productLayout4.newRows();
	Row productRow4 = null;

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

	//
	private Label orgLabel = new Label();
	private WTableDirEditor orgField;
	private int AD_Org_ID = 0;

	private Label lblFinishedProduct = new Label("Finished Goods");
	private WTableDirEditor FinishedproductSearch = null;
	private int Finished_M_Product_ID = 0;

	private Label lblProductUnit = new Label("Unit");
	private Label lblProductUnitVal = new Label("");
	private int C_UOM_ID = 0;

	private Label lblHSCode = new Label("HS Code");
	private Label lblHSCodeVal = new Label("");
	private int HS_Code_ID = 0;

	private Label submissiondateLabel = new Label();
	private WDateEditor submissiondateField = new WDateEditor();

	private Label validFromdateLabel = new Label("Valid From");
	private WDateEditor validFromdateField = new WDateEditor();

	private Label firstSaledateLabel = new Label("First Sale Date");
	private WDateEditor firstSaledateField = new WDateEditor();

	private Label bomLabel = new Label("BOM");
	private Listbox bomField = new Listbox();
	private int bom_ID = 0;

	private Label existingIOCLabel = new Label("Existing IOC");
	private Listbox ExistingIOCField = new Listbox();
	int T_IOC_ID = 0;

	private ArrayList ConsumedproductList = new ArrayList();
	private ArrayList ValueAdditionproductList = new ArrayList();
	private ArrayList BOMproductList = new ArrayList();

	int AD_Client_ID = 0;
	Timestamp validFrom = null;
	BigDecimal totalConsumptionAmt = Env.ZERO;
	BigDecimal totalValueAdditionAmt = Env.ZERO;
	BigDecimal totalFGAmt = Env.ZERO;
	boolean isDisable = false;
	///////////////////////////////////////////////////////////

	public WIOC() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createMainPanel();
			createSelectionPanel();
			addConsumedProductLinesPanel();
			addValueAdditionProductLinesPanel();
			addTotalPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init

	/**
	 * Dispose
	 */
	public void dispose() {

		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();
		if (grpSelectProd2 != null)
			grpSelectProd2.getChildren().clear();
		if (grpSelectProd3 != null) // total
			grpSelectProd3.getChildren().clear();

		ConsumedproductList.clear();
		ValueAdditionproductList.clear();

	} // dispose

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */
	MLookup lookupProductAll = null;
	MLookup lookupProductService = null;

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());

		validFromdateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		validFrom = (Timestamp) validFromdateField.getValue();

		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		int AD_Column_ID = 1402;
		lookupProductAll = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Table);
		FinishedproductSearch = new WTableDirEditor("M_Product_ID", true, false, true, lookupProductAll);
		FinishedproductSearch.addValueChangeListener(this);

		String ValidationCode = " M_Product.isActive = 'Y' and M_Product.producttype in  ('E','S') and M_Product.IsValueAddition ='Y' ";
		lookupProductService = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "M_Product_ID", 0, false, ValidationCode);

	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		orgLabel.setValue("BIN");
		orgLabel.setTooltiptext(versionNo);
		submissiondateLabel.setText("Submission Date");

		Caption caption = new Caption("Finished Goods");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.appendChild(parameterLayout);

		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#F6F5F2");

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 3);
		orgField.setValue(AD_Org_ID);

		row1.appendCellChild(lblFinishedProduct, 1);
		row1.appendCellChild(FinishedproductSearch.getComponent(), 3);

		row1.appendCellChild(lblProductUnit, 1);
		row1.appendCellChild(lblProductUnitVal, 3);

		row1.appendCellChild(lblHSCode, 1);
		row1.appendCellChild(lblHSCodeVal, 5);

		row1 = rows.newRow();
		row1.setStyle("background-color:#F6F5F2");

		KeyNamePair[] bomKeyNamePair = getBOM(Finished_M_Product_ID);
		bomField.setRows(1);
		bomField.setMold("select");
		for (int i = 0; i < bomKeyNamePair.length; i++) {
			bomField.appendItem(bomKeyNamePair[i].getName(), bomKeyNamePair[i]);
		}
		bomLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(bomLabel, 1);
		row1.appendCellChild(bomField, 3);
		bomField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(bomField, "100%");

		row1.appendCellChild(validFromdateLabel, 1);
		row1.appendCellChild(validFromdateField.getComponent(), 3);

		bomKeyNamePair = getExistingIOC(Finished_M_Product_ID, validFrom);
		ExistingIOCField.setRows(1);
		ExistingIOCField.setMold("select");
		for (int i = 0; i < bomKeyNamePair.length; i++) {
			ExistingIOCField.appendItem(bomKeyNamePair[i].getName(), bomKeyNamePair[i]);
		}
		row1.appendCellChild(existingIOCLabel, 1);
		row1.appendCellChild(ExistingIOCField, 3);
		ExistingIOCField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(ExistingIOCField, "100%");

		row1.appendCellChild(submissiondateLabel, 1);
		row1.appendCellChild(submissiondateField.getComponent(), 2);

		row1.appendCellChild(firstSaledateLabel, 1);
		row1.appendCellChild(firstSaledateField.getComponent(), 2);

		grpSelectionPanel.appendChild(caption);
		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);

		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		ZKUpdateUtil.setWidth(FinishedproductSearch.getComponent(), "100%");
		ZKUpdateUtil.setWidth(lblHSCodeVal, "100%");

		orgLabel.setStyle("font-weight:bold");
		validFromdateLabel.setStyle("font-weight:bold");
		lblFinishedProduct.setStyle("font-weight:bold");
		lblHSCode.setStyle("font-weight:bold");
		bomLabel.setStyle("font-weight:bold");
		submissiondateLabel.setStyle("font-weight:bold");
		lblProductUnit.setStyle("font-weight:bold");
		lblHSCodeVal.setStyle("font-size:10px");
		existingIOCLabel.setStyle("font-weight: bold;");
		firstSaledateLabel.setStyle("font-weight: bold;");
	} // createSelectionPanel

	private KeyNamePair[] getExistingIOC(int finished_M_Product_ID, Timestamp validFrom) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "select ti.t_ioc_id,ti.validfrom::date from t_ioc ti	where AD_Client_ID = " + AD_Client_ID
				+ " and ti.m_product_id = " + finished_M_Product_ID + " and ti.AD_org_ID = "+AD_Org_ID
						+ "  order by ti.validfrom::date ";
		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getBOM(int produce_M_Product_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "select ppb.pp_product_bom_id,ppb.name from pp_product_bom ppb " + "	where AD_Client_ID = "
				+ AD_Client_ID + " and ppb.m_product_id = " + produce_M_Product_ID;
		return DB.getKeyNamePairs(sql, true);
	}

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		form.getChildren().clear();

		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(grpSelectProd2);
		form.appendChild(grpSelectProd3);
		form.appendChild(confirmPanel);
		form.setBorder("normal");

		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Products In Location"));
		grpSelectProd.getChildren().clear();

		grpSelectionPanel
				.setStyle("background-color: #f0eeff;height:20%;top:0%; width:99%;position:absolute; overflow:auto");
		grpSelectProd
				.setStyle("background-color: #f0eeff;height:40%;top:20%; width:99%;position:absolute; overflow:auto");
		grpSelectProd2.setStyle(
				"background-color: #f0eeff;height:35%;top:60%;width:60%;left:0%;position:absolute; overflow:auto");
		grpSelectProd3.setStyle(
				"background-color: #f0eeff;height:35%;top:60%;width:39%;left:60%;position:absolute; overflow:auto");
		confirmPanel.setStyle(
				"background-color: #f0eeff;height:1%; width:100%;top:95%; position:absolute; right:2%;overflow:auto");

		confirmPanel.setEnabled("Ok", true);
	} // createMainPanel

	private void addConsumedProductLinesPanel() {
		// add 5 lines
		add5BlankLineConsumption();
		addConsumedProductLines();
	}

	private void addValueAdditionProductLinesPanel() {
		// add 5 lines
		add5BlankLineValueAddition();
		addValueAdditionproductLines();
	}

	private void addTotalPanel() {

		grpSelectProd3.getChildren().clear();
		if (productRows4 != null) {
			productRows4.getChildren().clear();
		}

		if (productRow4 != null) {
			productRow4.getChildren().clear();
		}

		if (productListPanel4 != null) {
			productListPanel4.getChildren().clear();
		}

		grpSelectProd3.appendChild(productListPanel4);
		productListPanel4.setStyle("height:90%; width:100%; overflow:auto");
		productListPanel4.appendChild(productLayout4);

		productRow4 = productRows4.newRow();
		productRow4
				.setStyle("background-color: #c6efeb;color:#800000; font-weight:bold;height:20px;border-bottom:none");

		Label t = new Label("Total Consumtion Amount: ");
		productRow4.appendCellChild(t, 1);
		t.setStyle("font-weight: bold;color:#666699");

		t = new Label("" + totalConsumptionAmt.setScale(6, BigDecimal.ROUND_HALF_EVEN));
		productRow4.appendCellChild(t, 1);
		t.setStyle("font-weight: bold;color:#666699");

		productRow4 = productRows4.newRow();
		productRow4
				.setStyle("background-color: #F5F5F5;color:#800000; font-weight:bold;height:20px;border-bottom:none");

		t = new Label("Total Value Addition Amount: ");
		productRow4.appendCellChild(t, 1);
		t.setStyle("font-weight: bold;color:#666699");

		t = new Label("" + totalValueAdditionAmt.setScale(6, BigDecimal.ROUND_HALF_EVEN));
		productRow4.appendCellChild(t, 1);
		t.setStyle("font-weight: bold;color:#666699");

		productRow4 = productRows4.newRow();
		productRow4
				.setStyle("background-color: #c6efeb;color:#800000; font-weight:bold;height:20px;border-bottom:none");

		t = new Label("Total Finished Goods Amount: ");
		productRow4.appendCellChild(t, 1);
		t.setStyle("font-weight: bold;color:#666699");

		t = new Label("" + totalFGAmt.setScale(6, BigDecimal.ROUND_HALF_EVEN));
		productRow4.appendCellChild(t, 1);
		t.setStyle("font-weight: bold;color:#666699");
	}

	private void add5BlankLineValueAddition() {
		for (int i = 0; i < 5; i++) {
			WSearchEditor ValueAdditionproductSearch = new WSearchEditor("M_Product_ID", true, false, true,
					lookupProductService);
			ValueAdditionproductSearch.addValueChangeListener(this);

			WNumberEditor ValueAdditionPriceFieldline = new WNumberEditor();
			WNumberEditor ValueAdditionAmountPercentFieldline = new WNumberEditor();

			Vector line = new Vector();
			line.add(ValueAdditionproductSearch);
			line.add(ValueAdditionAmountPercentFieldline);
			line.add(ValueAdditionPriceFieldline);
			line.add(0); // lineID 3
			line.add(Env.ZERO); // erpPrice 4
			ValueAdditionproductList.add(line);
		}
	}

	private void add5BlankLineConsumption() {
		for (int i = 0; i < 5; i++) {
			WSearchEditor ConsumedproductSearch = new WSearchEditor("M_Product_ID", true, false, true,
					lookupProductAll);
			ConsumedproductSearch.addValueChangeListener(this);

			WNumberEditor ERPPriceFieldline = new WNumberEditor();
			WNumberEditor UnitPriceFieldline = new WNumberEditor();
			WNumberEditor ConsumptionQtyFieldline = new WNumberEditor();
			WNumberEditor WastageQtyFieldline = new WNumberEditor();
			WNumberEditor totalQtyField = new WNumberEditor();
			WNumberEditor totalAmtField = new WNumberEditor();
			WNumberEditor percentField = new WNumberEditor();

			Vector line = new Vector();
			line.add(ConsumedproductSearch);
			line.add(new Label());
			line.add(ERPPriceFieldline);
			line.add(UnitPriceFieldline);
			line.add(ConsumptionQtyFieldline);
			line.add(WastageQtyFieldline);
			line.add(totalQtyField);
			line.add(totalAmtField);
			line.add(0); // lineID 8
			line.add(percentField); // lineID 9
			ConsumedproductList.add(line);

		}
	}

	public void addConsumedProductLines() {

		grpSelectProd.getChildren().clear();
		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}

		if (productListPanel != null) {
			productListPanel.getChildren().clear();
		}

		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}
		if (productColRow1 != null) {
			productColRow1.getChildren().clear();
		}

		if (ConsumedproductList != null && ConsumedproductList.size() > 0) {
			productColRow1 = productRows1.newRow();
			productColRow1.setStyle(
					"background-color: #c6efeb;color:#800000; font-weight:bold;height:20px;border-bottom:none");

			Label t = new Label("Product");
			productColRow1.appendCellChild(t, 6);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("UOM");
			productColRow1.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("ERP Price");
			productColRow1.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Unit Price");
			productColRow1.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Consumption Qty");
			productColRow1.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Percent");
			productColRow1.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Wastage Qty");
			productColRow1.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Total Qty");
			//productColRow1.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Total Amount");
			productColRow1.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			// ========for extra panel

			Caption caption = new Caption("Consumed Selection"); // 01 Aug 09
			grpSelectProd.appendChild(caption);

			HeaderPanel.appendChild(entryPanelLayout);
			HeaderPanel.setStyle("height:32px;width:99.5%;");
			grpSelectProd.appendChild(HeaderPanel);
			// end

			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:74%; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);

			BigDecimal total_AvlQty = Env.ZERO;
			for (int i = 0; i < ConsumedproductList.size(); i++) {
				Vector productLine = (Vector) ConsumedproductList.get(i);
				addProductConsumedLine(productLine, i);
			}
		}
	} // addBOMLines

	int M_Product_ID = 0;
	private void addProductConsumedLine(Vector productLine, int i) {

		WSearchEditor ConsumedproductSearch = (WSearchEditor) productLine.get(0);
		Label uoml = (Label) productLine.get(1);
		WNumberEditor ERPPriceFieldline = (WNumberEditor) productLine.get(2);
		WNumberEditor UnitPriceFieldline = (WNumberEditor) productLine.get(3);
		WNumberEditor ConsumptionQtyFieldline = (WNumberEditor) productLine.get(4);
		WNumberEditor WastageQtyFieldline = (WNumberEditor) productLine.get(5);
		WNumberEditor totalQtyField = (WNumberEditor) productLine.get(6);
		WNumberEditor totalAmtField = (WNumberEditor) productLine.get(7);
		WNumberEditor percentField = (WNumberEditor) productLine.get(9);

		productRow = productRows.newRow();
		if (i % 2 == 0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");

		productRow.appendCellChild(ConsumedproductSearch.getComponent(), 6);
		ZKUpdateUtil.setWidth(ConsumedproductSearch.getComponent(), "100%");
		
		productRow.appendCellChild(uoml, 2);

		productRow.appendCellChild(ERPPriceFieldline.getComponent(), 2);
		ERPPriceFieldline.addValueChangeListener(this);
		ERPPriceFieldline.setReadWrite(false);
		//ERPPriceFieldline.getComponent().getDecimalbox().setScale(6);	

		productRow.appendCellChild(UnitPriceFieldline.getComponent(), 2);
		UnitPriceFieldline.addValueChangeListener(this);
		//UnitPriceFieldline.getComponent().getDecimalbox().setScale(6);	
		
		productRow.appendCellChild(ConsumptionQtyFieldline.getComponent(), 2);
		ConsumptionQtyFieldline.addValueChangeListener(this);
		ConsumptionQtyFieldline.getComponent().getDecimalbox().setScale(6);	
		
		productRow.appendCellChild(percentField.getComponent(), 2);
		percentField.addValueChangeListener(this);
		percentField.getComponent().getDecimalbox().setScale(6);	

		productRow.appendCellChild(WastageQtyFieldline.getComponent(), 2);
		WastageQtyFieldline.addValueChangeListener(this);
		WastageQtyFieldline.getComponent().getDecimalbox().setScale(6);	

		//productRow.appendCellChild(totalQtyField.getComponent(), 2);
		totalQtyField.addValueChangeListener(this);
		totalQtyField.setReadWrite(false);
		totalQtyField.getComponent().getDecimalbox().setScale(6);	
		
		productRow.appendCellChild(totalAmtField.getComponent(), 2);
		totalAmtField.addValueChangeListener(this);
		//totalAmtField.getComponent().getDecimalbox().setScale(6);	
	}

	public void addValueAdditionproductLines() {

		grpSelectProd2.getChildren().clear();
		if (productRows2 != null) {
			productRows2.getChildren().clear();
		}

		if (productRow2 != null) {
			productRow2.getChildren().clear();
		}

		if (productListPanel2 != null) {
			productListPanel2.getChildren().clear();
		}

		if (productRows3 != null) {
			productRows3.getChildren().clear();
		}
		if (productColRow3 != null) {
			productColRow3.getChildren().clear();
		}

		if (ValueAdditionproductList != null && ValueAdditionproductList.size() > 0) {
			productColRow3 = productRows3.newRow();
			productColRow3.setStyle(
					"background-color: #c6efeb;color:#800000; font-weight:bold;height:20px;border-bottom:none");

			Label t = new Label("Value Addition");
			productColRow3.appendCellChild(t, 4);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Percent");
			//productColRow3.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Amount");
			productColRow3.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			Caption caption = new Caption("Value Addition Expenses");
			grpSelectProd2.appendChild(caption);

			// ========for extra panel
			HeaderPanel2.appendChild(entryPanelLayout2);
			HeaderPanel2.setStyle("height:32px;width:99.5%;");
			grpSelectProd2.appendChild(HeaderPanel2);
			// end

			grpSelectProd2.appendChild(productListPanel2);
			productListPanel2.setStyle("height:68%; width:100%; overflow:auto");
			productListPanel2.appendChild(productLayout2);

			BigDecimal total_AvlQty = Env.ZERO;
			for (int i = 0; i < ValueAdditionproductList.size(); i++) {
				Vector productLine = (Vector) ValueAdditionproductList.get(i);
				addProductValueAdditionLine(productLine, i);
			}
		}
	} // addBOMLines

	private void addProductValueAdditionLine(Vector productLine, int i) {
		//
		WSearchEditor ValueAdditionproductSearch = (WSearchEditor) productLine.get(0);
		WNumberEditor ValueAdditionAmountPercentFieldline = (WNumberEditor) productLine.get(1);
		WNumberEditor ValueAdditionPriceFieldline = (WNumberEditor) productLine.get(2);

		productRow2 = productRows2.newRow();
		if (i % 2 == 0)
			productRow2.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow2.setStyle("border-width:0.1px;background: #F5F5F5");

		productRow2.appendCellChild(ValueAdditionproductSearch.getComponent(), 4);
		ZKUpdateUtil.setWidth(ValueAdditionproductSearch.getComponent(), "100%");
		
		//productRow2.appendCellChild(ValueAdditionAmountPercentFieldline.getComponent(), 2);
		ValueAdditionAmountPercentFieldline.getComponent().getDecimalbox().setScale(6);	
		
		productRow2.appendCellChild(ValueAdditionPriceFieldline.getComponent(), 2);
		//ValueAdditionPriceFieldline.getComponent().getDecimalbox().setScale(6);	

		ValueAdditionAmountPercentFieldline.addValueChangeListener(this);
		ValueAdditionPriceFieldline.addValueChangeListener(this);
	}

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
		} else if (source == bomField) {
			bom_ID = 0;
			ListItem listitemLocator = bomField.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				bom_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
			}

			// clear existing IOC
			T_IOC_ID = 0;
			ExistingIOCField.setValue(null);

			clearHeader();
			
			// check existing record in custom table
			addConsumeAndValueExpensesFromBOM();
			addConsumedProductLines();
			addValueAdditionproductLines();
			updateConsume_VA_QtyandPrice(null);
			addTotalPanel();
			enableOK();
		} else if (source == ExistingIOCField) {
			T_IOC_ID = 0;
			ListItem listitemLocator = ExistingIOCField.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				T_IOC_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
			}

			//
			bom_ID = 0;
			bomField.setValue(null);

			clearHeader();
			// check existing record in custom table
			addConsumeAndValueExpensesFromExistingIOC();
			addConsumedProductLines();
			addValueAdditionproductLines();
			updateConsume_VA_QtyandPrice(null);
			addTotalPanel();
			enableOK();
			

			if (T_IOC_ID > 0) {
				X_T_IOC ioc = new X_T_IOC(Env.getCtx(), T_IOC_ID, null);
				validFromdateField.setValue(ioc.getValidFrom());
				submissiondateField.setValue(ioc.getDateTrx());
				firstSaledateField.setValue(ioc.getFirstSale());
				if (ioc.getDateTrx() != null) {
					isDisable = true;
					confirmPanel.setEnabled("Ok", false);
				}else {
					isDisable = false;
				}
			}
		}
		// OK
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			if (isEntered) {
				// return;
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

	private void clearHeader() {
		submissiondateField.setValue(null);
		validFromdateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		firstSaledateField.setValue(null);
	}

	private void updateConsume_VA_QtyandPrice(Object source) 
	{
		BigDecimal totalQty = Env.ZERO;
		BigDecimal totalAmt = Env.ZERO;
		BigDecimal ERPPrice = Env.ZERO;
		BigDecimal UnitPrice = Env.ZERO;
		BigDecimal ConsumptionQty = Env.ZERO;
		BigDecimal WastageQty = Env.ZERO;
		BigDecimal percent = Env.ZERO;

		totalConsumptionAmt = Env.ZERO;
		totalValueAdditionAmt = Env.ZERO;
		totalFGAmt = Env.ZERO;

		// ConsumedproductList
		for (int i = 0; i < ConsumedproductList.size(); i++) {
			Vector productLine = (Vector) ConsumedproductList.get(i);
			WNumberEditor ERPPriceFieldline = (WNumberEditor) productLine.get(2);
			WNumberEditor UnitPriceFieldline = (WNumberEditor) productLine.get(3);
			WNumberEditor ConsumptionQtyFieldline = (WNumberEditor) productLine.get(4);
			WNumberEditor WastageQtyFieldline = (WNumberEditor) productLine.get(5);
			WNumberEditor totalQtyField = (WNumberEditor) productLine.get(6);
			WNumberEditor totalAmtField = (WNumberEditor) productLine.get(7);
			WNumberEditor percentField = (WNumberEditor) productLine.get(9);
			
			ERPPrice = (BigDecimal) ERPPriceFieldline.getValue();
			UnitPrice = (BigDecimal) UnitPriceFieldline.getValue();
			ConsumptionQty = (BigDecimal) ConsumptionQtyFieldline.getValue();
			WastageQty = (BigDecimal) WastageQtyFieldline.getValue();
			percent = (BigDecimal) percentField.getValue();

			if (ERPPrice == null)
				ERPPrice = Env.ZERO;
			if (UnitPrice == null)
				UnitPrice = Env.ZERO;
			if (ConsumptionQty == null)
				ConsumptionQty = Env.ZERO;
			if (WastageQty == null)
				WastageQty = Env.ZERO;
			if (percent == null)
				percent = Env.ZERO;

			WSearchEditor ConsumedproductSearch = (WSearchEditor) productLine.get(0);
			M_Product_ID = 0;
			String productID = "" + ConsumedproductSearch.getValue();
			if (ConsumedproductSearch.getValue() != null)
				M_Product_ID = Integer.valueOf(productID);
			
			if(M_Product_ID > 0) {
				MProductExt product = new MProductExt(Env.getCtx(), M_Product_ID, null); 				
				if(product.isItem()) { //item
					if (ConsumptionQty.compareTo(Env.ZERO) == 1 && WastageQty.compareTo(Env.ZERO) == 1
							  && source != null ) {
						if(source  == WastageQtyFieldline) {
							percent = (WastageQty.divide(ConsumptionQty,10, BigDecimal.ROUND_HALF_EVEN))
									.multiply(Env.ONEHUNDRED)
									.setScale(6, BigDecimal.ROUND_HALF_EVEN);
															
							percentField.setValue("" + percent);
						}
					}
								
					// depends on ConsumptionQty --> wastage qty
					if (ConsumptionQty.compareTo(Env.ZERO) == 1 && percent.compareTo(Env.ZERO) == 1
							 && (source == null || source  == ConsumptionQtyFieldline || source  == percentField )
							 ) {
						WastageQty = ConsumptionQty.multiply((percent.divide(Env.ONEHUNDRED, 10, BigDecimal.ROUND_HALF_EVEN)))
								.setScale(6, BigDecimal.ROUND_HALF_EVEN);
						WastageQtyFieldline.setValue("" + WastageQty);
					}
					
					totalQty = ConsumptionQty ; //.add(WastageQty);
					totalAmt = totalQty.multiply(UnitPrice);

					totalQtyField.setValue(totalQty);
					totalAmtField.setValue(totalAmt);
					
					totalAmtField.setReadWrite(false);
					
				}else { //service/asset/expense
					if(source  == UnitPriceFieldline) {
						UnitPrice = (BigDecimal) UnitPriceFieldline.getValue();
						totalAmt = UnitPrice;
						totalAmtField.setValue(totalAmt);
					}else {
						totalAmt = (BigDecimal) totalAmtField.getValue();
					}
					
					ConsumptionQtyFieldline.setReadWrite(false);
				    percentField.setReadWrite(false);
				    WastageQtyFieldline.setReadWrite(false);
				}
			}		
			if(totalAmt != null)
				totalConsumptionAmt = totalConsumptionAmt.add(totalAmt);
		}

		// ValueAdditionproductList
		BigDecimal ValueAdditionPrice = Env.ZERO;
		percent = Env.ZERO;
		for (int i = 0; i < ValueAdditionproductList.size(); i++) {
			Vector productLine = (Vector) ValueAdditionproductList.get(i);
			ValueAdditionPrice = Env.ZERO;
			WNumberEditor ValueAdditionAmountPercentFieldline = (WNumberEditor) productLine.get(1);
			WNumberEditor ValueAdditionPriceFieldline = (WNumberEditor) productLine.get(2);

			percent = (BigDecimal) ValueAdditionAmountPercentFieldline.getValue();
			if (percent == null)
				percent = Env.ZERO;

			if (ValueAdditionPriceFieldline.getValue() != null)
				ValueAdditionPrice = (BigDecimal) ValueAdditionPriceFieldline.getValue();

			if (totalConsumptionAmt.compareTo(Env.ZERO) == 1 && percent.compareTo(Env.ZERO) == 1) {
				ValueAdditionPrice = totalConsumptionAmt
						.multiply((percent.divide(Env.ONEHUNDRED, 10, BigDecimal.ROUND_HALF_EVEN)))
						.setScale(6, BigDecimal.ROUND_HALF_EVEN);
				ValueAdditionPriceFieldline.setValue("" + ValueAdditionPrice);
			}
			totalValueAdditionAmt = totalValueAdditionAmt.add(ValueAdditionPrice);
		}

		totalFGAmt = totalFGAmt.add(totalValueAdditionAmt).add(totalConsumptionAmt);
	}

	private void addConsumeAndValueExpensesFromExistingIOC() {

		dispose();
		BOMproductList.clear();
		// pick from ExistingIOC
		String sql = "select ti.t_iocline_id from t_iocline ti where ti.isactive ='Y' and ti.t_ioc_id =  " + T_IOC_ID;

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				BOMproductList.add(rs.getInt(1));
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		// filter & create data list
		int material_M_Product_ID = 0;
		MProduct mp = null;
		BigDecimal pcost = Env.ZERO;
		BigDecimal pQty = Env.ZERO;
		for (int i = 0; i < BOMproductList.size(); i++) {
			int line_ID = (Integer) BOMproductList.get(i);
			X_T_IOCLine iocLine = new X_T_IOCLine(Env.getCtx(), line_ID, null);
			material_M_Product_ID = iocLine.getM_Product_ID();
			mp = new MProduct(Env.getCtx(), material_M_Product_ID, null);

			if (iocLine.getIOCLIneType().equals("V")) {

				WNumberEditor ValueAdditionPriceFieldline = new WNumberEditor();
				ValueAdditionPriceFieldline.setValue(iocLine.getTotalAmt());

				WNumberEditor ValueAdditionAmountPercentFieldline = new WNumberEditor();
				ValueAdditionAmountPercentFieldline.setValue(iocLine.getPercent());

				WSearchEditor ValueAdditionproductSearch = new WSearchEditor("M_Product_ID", true, false, true,
						lookupProductService);
				ValueAdditionproductSearch.addValueChangeListener(this);
				ValueAdditionproductSearch.setValue("" + material_M_Product_ID);

				Vector line = new Vector();
				line.add(ValueAdditionproductSearch);
				line.add(ValueAdditionAmountPercentFieldline);
				line.add(ValueAdditionPriceFieldline);
				line.add(iocLine.getT_IOCLine_ID()); // lineID 3
				line.add(iocLine.getPriceActual()); // pcost 4
				ValueAdditionproductList.add(line);

			} else {

				WNumberEditor ERPPriceFieldline = new WNumberEditor();
				WNumberEditor UnitPriceFieldline = new WNumberEditor();
				WNumberEditor ConsumptionQtyFieldline = new WNumberEditor();
				WNumberEditor WastageQtyFieldline = new WNumberEditor();
				WNumberEditor totalQtyField = new WNumberEditor();
				WNumberEditor totalAmtField = new WNumberEditor();

				ERPPriceFieldline.setValue(iocLine.getPriceActual());
				UnitPriceFieldline.setValue(iocLine.getPriceEntered());
				ConsumptionQtyFieldline.setValue(iocLine.getQty());
				WastageQtyFieldline.setValue(iocLine.getQtyWastage());
				totalQtyField.setValue(iocLine.getTotalQty());
				totalAmtField.setValue(iocLine.getTotalAmt());

				WSearchEditor ConsumedproductSearch = new WSearchEditor("M_Product_ID", true, false, true,
						lookupProductAll);
				ConsumedproductSearch.addValueChangeListener(this);
				ConsumedproductSearch.setValue("" + material_M_Product_ID);

				WNumberEditor percentField = new WNumberEditor();
				percentField.setValue(iocLine.getPercent());

				Label uomL = new Label(mp.getUOMSymbol());

				Vector line = new Vector();
				line.add(ConsumedproductSearch);
				line.add(uomL);
				line.add(ERPPriceFieldline);
				line.add(UnitPriceFieldline);
				line.add(ConsumptionQtyFieldline);
				line.add(WastageQtyFieldline);
				line.add(totalQtyField);
				line.add(totalAmtField);
				line.add(iocLine.getT_IOCLine_ID()); // lineID 8
				line.add(percentField); // 9
				ConsumedproductList.add(line);
			}
		}

		add5BlankLineConsumption();
		add5BlankLineValueAddition();

	}

	private void isCheck() {

		try {

			String isPeriodOpen = isPeriodOpen();
			if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
				isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
				// FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				// isEntered = false;
				// return;
			}

			if (AD_Org_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Select BIN");
				isEntered = false;
				return;
			}

			if (Finished_M_Product_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Finished Goods");
				isEntered = false;
				return;
			}

			if (ConsumedproductList.size() <= 0 && ValueAdditionproductList.size() <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "No entry found for Consumed/Value Addition ");
				isEntered = false;
				return;
			}

			if (T_IOC_ID > 0) {
				X_T_IOC ioc = new X_T_IOC(Env.getCtx(), T_IOC_ID, null);
				if (ioc.getDateTrx() != null) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "Already Submitted.");
					isEntered = false;
					return;
				}
			}

			BigDecimal TotalQty = Env.ZERO;
			BigDecimal TotalMovementQty = Env.ZERO;
			String productName = "";
			MProduct product1 = null;
			String givenMovementList_msg = "<b><font size=2>Confirm IOC.</font></b>";

			Timestamp DateTrx = (Timestamp) submissiondateField.getValue();

			if (DateTrx != null) {
				givenMovementList_msg = givenMovementList_msg
						+ "\n<font color=red size=3><b> Record can't be editable Next time For submission date</b> </font>";
			}
			/*
			 * givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>"
			 * + "<tr>" + "<td BGCOLOR='#C0C0C0'><font size=1>Product</font></td>" +
			 * "<td BGCOLOR='#87AFC7'><font size=1>Attribute Set Instance</font></td>" +
			 * "<td BGCOLOR='#33ccff'><font size=1>AvlQty</font></td>" +
			 * "<td BGCOLOR='#33FFCC'><font size=1>IssueQty</font></td>" + "</tr>";
			 */
			boolean isAtLeastOneSelected = false;
			int M_Product_ID = 0;
			BigDecimal totalAmt = Env.ZERO;
			for (int i = 0; i < ConsumedproductList.size(); i++) {
				M_Product_ID = 0;
				Vector productLine = (Vector) ConsumedproductList.get(i);
				WSearchEditor ConsumedproductSearch = (WSearchEditor) productLine.get(0);
				String productID = "" + ConsumedproductSearch.getValue();
				if (ConsumedproductSearch.getValue() != null)
					M_Product_ID = Integer.valueOf(productID);

				if (M_Product_ID <= 0)
					continue;

				isAtLeastOneSelected = true;
				MProductExt product = new MProductExt(Env.getCtx(), M_Product_ID, null);

				WNumberEditor totalAmtField = (WNumberEditor) productLine.get(7);
				totalAmt = (BigDecimal) totalAmtField.getValue();

				if(totalAmt == null)
					totalAmt =Env.ZERO;
				
				if (totalAmt.compareTo(Env.ZERO) <= 0) {
					FDialog.error(m_WindowNo, form, "Error",
							"Price/Qty not found for Consume Product [ " + product.getValue() + " ]");
					isEntered = false;// 29 July 09
					return;
				}
			}

			BigDecimal ValueAdditionPrice = Env.ZERO;
			for (int i = 0; i < ValueAdditionproductList.size(); i++) {

				ValueAdditionPrice = Env.ZERO;
				M_Product_ID = 0;

				Vector productLine = (Vector) ValueAdditionproductList.get(i);
				WNumberEditor ValueAdditionAmountPercentFieldline = (WNumberEditor) productLine.get(1);
				WNumberEditor ValueAdditionPriceFieldline = (WNumberEditor) productLine.get(2);

				if (ValueAdditionPriceFieldline.getValue() != null)
					ValueAdditionPrice = (BigDecimal) ValueAdditionPriceFieldline.getValue();

				WSearchEditor ValueAdditionproductSearch = (WSearchEditor) productLine.get(0);
				String productID = "" + ValueAdditionproductSearch.getValue();
				if (ValueAdditionproductSearch.getValue() != null)
					M_Product_ID = Integer.valueOf(productID);

				if (M_Product_ID <= 0)
					continue;

				isAtLeastOneSelected = true;
				MProductExt product = new MProductExt(Env.getCtx(), M_Product_ID, null);

				if (ValueAdditionPrice.compareTo(Env.ZERO) <= 0) {
					FDialog.error(m_WindowNo, form, "Error",
							"Price not found for Value Addition [ " + product.getValue() + " ]");
					isEntered = false;// 29 July 09
					return;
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
			e1.printStackTrace();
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

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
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

		boolean isCommit = true;
		Timestamp ValidFrom = (Timestamp) validFromdateField.getValue();
		Timestamp submissiondate = (Timestamp) submissiondateField.getValue();
		Timestamp FirstSaledate = (Timestamp) firstSaledateField.getValue();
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

				MProductExt produceProduct = new MProductExt(Env.getCtx(), Finished_M_Product_ID, get_TrxName());

				// save FG
				X_T_IOC ioc = new X_T_IOC(Env.getCtx(), T_IOC_ID, get_TrxName());
				ioc.setAD_Org_ID(AD_Org_ID);
				ioc.setM_Product_ID(Finished_M_Product_ID);
				ioc.setC_UOM_ID(C_UOM_ID);
				ioc.setValidFrom(ValidFrom);
				ioc.setDateTrx(submissiondate); // submission date
				ioc.setCustomsTariffNumber_ID(HS_Code_ID);
				ioc.setPP_Product_BOM_ID(bom_ID);
				ioc.setFirstSale(FirstSaledate);
				ioc.setTotalAmt(totalFGAmt);
				ioc.setTotalPrice(totalValueAdditionAmt);
				ioc.setTotalConsPrice(totalConsumptionAmt);

				if (!ioc.save()) {
					isCommit = false;
					info = info + "Finished Goods not saved. ";
				} else {
					T_IOC_ID = ioc.get_ID();
				}

				// save consume
				BigDecimal totalQty = Env.ZERO;
				BigDecimal totalAmt = Env.ZERO;
				BigDecimal ERPPrice = Env.ZERO;
				BigDecimal UnitPrice = Env.ZERO;
				BigDecimal ConsumptionQty = Env.ZERO;
				BigDecimal WastageQty = Env.ZERO;
				BigDecimal percent = Env.ZERO;

				int T_IOCLine_ID = 0;
				int M_Product_ID = 0;
				for (int i = 0; i < ConsumedproductList.size() && isCommit; i++) {
					T_IOCLine_ID = 0;
					M_Product_ID = 0;
					Vector productLine = (Vector) ConsumedproductList.get(i);
					WSearchEditor ConsumedproductSearch = (WSearchEditor) productLine.get(0);
					String productID = "" + ConsumedproductSearch.getValue();
					if (ConsumedproductSearch.getValue() != null)
						M_Product_ID = Integer.valueOf(productID);

					if (M_Product_ID <= 0)
						continue;

					MProductExt mp = new MProductExt(Env.getCtx(), M_Product_ID, null);
					WNumberEditor ERPPriceFieldline = (WNumberEditor) productLine.get(2);
					WNumberEditor UnitPriceFieldline = (WNumberEditor) productLine.get(3);
					WNumberEditor ConsumptionQtyFieldline = (WNumberEditor) productLine.get(4);
					WNumberEditor WastageQtyFieldline = (WNumberEditor) productLine.get(5);
					WNumberEditor totalQtyField = (WNumberEditor) productLine.get(6);
					WNumberEditor totalAmtField = (WNumberEditor) productLine.get(7);
					WNumberEditor percentField = (WNumberEditor) productLine.get(9);

					ERPPrice = (BigDecimal) ERPPriceFieldline.getValue();
					UnitPrice = (BigDecimal) UnitPriceFieldline.getValue();
					ConsumptionQty = (BigDecimal) ConsumptionQtyFieldline.getValue();
					WastageQty = (BigDecimal) WastageQtyFieldline.getValue();
					totalQty = (BigDecimal) totalQtyField.getValue();
					totalAmt = (BigDecimal) totalAmtField.getValue();
					T_IOCLine_ID = (Integer) productLine.get(8);
					percent = (BigDecimal) percentField.getValue();

					X_T_IOCLine iocLine = new X_T_IOCLine(Env.getCtx(), T_IOCLine_ID, get_TrxName());
					iocLine.setT_IOC_ID(T_IOC_ID);
					iocLine.setAD_Org_ID(AD_Org_ID);
					iocLine.setM_Product_ID(M_Product_ID);
					iocLine.setC_UOM_ID(mp.getC_UOM_ID());
					iocLine.setPriceActual(ERPPrice);
					iocLine.setPriceEntered(UnitPrice);
					iocLine.setQty(ConsumptionQty);
					iocLine.setQtyWastage(WastageQty);
					iocLine.setTotalQty(totalQty);
					iocLine.setTotalAmt(totalAmt);
					iocLine.setCustomsTariffNumber_ID(mp.getCustomsTariffNumber_ID());
					iocLine.setIOCLIneType("C");
					iocLine.setPercent(percent);
					if (!iocLine.save()) {
						isCommit = false;
						info = info + "Consumption not saved. ";
					}
				}

				// value addition
				BigDecimal ValueAdditionPrice = Env.ZERO;
				ERPPrice = Env.ZERO;
				percent = Env.ZERO;
				for (int i = 0; i < ValueAdditionproductList.size(); i++) {

					ValueAdditionPrice = Env.ZERO;
					ERPPrice = Env.ZERO;
					M_Product_ID = 0;
					percent = Env.ZERO;

					Vector productLine = (Vector) ValueAdditionproductList.get(i);
					WSearchEditor ValueAdditionproductSearch = (WSearchEditor) productLine.get(0);

					String productID = "" + ValueAdditionproductSearch.getValue();
					if (ValueAdditionproductSearch.getValue() != null)
						M_Product_ID = Integer.valueOf(productID);

					if (M_Product_ID <= 0)
						continue;

					MProductExt mp = new MProductExt(Env.getCtx(), M_Product_ID, null);
					WNumberEditor ValueAdditionAmountPercentFieldline = (WNumberEditor) productLine.get(1);
					WNumberEditor ValueAdditionPriceFieldline = (WNumberEditor) productLine.get(2);
					ValueAdditionPrice = (BigDecimal) ValueAdditionPriceFieldline.getValue();
					T_IOCLine_ID = (Integer) productLine.get(3);
					ERPPrice = (BigDecimal) productLine.get(4);

					X_T_IOCLine iocLine = new X_T_IOCLine(Env.getCtx(), T_IOCLine_ID, get_TrxName());
					iocLine.setT_IOC_ID(T_IOC_ID);
					iocLine.setAD_Org_ID(AD_Org_ID);
					iocLine.setM_Product_ID(M_Product_ID);
					iocLine.setC_UOM_ID(mp.getC_UOM_ID());
					iocLine.setPriceActual(ERPPrice);
					iocLine.setTotalAmt(ValueAdditionPrice);
					iocLine.setCustomsTariffNumber_ID(mp.getCustomsTariffNumber_ID());
					iocLine.setIOCLIneType("V");
					iocLine.setPercent(percent);
					if (!iocLine.save()) {
						isCommit = false;
						info = info + "Value Addition not saved. ";
					}
				}

				// commit.........
				if (isCommit) {
					trx.commit();
					isSave = true;
					info = info + "Data Saved.";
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

		if (name.equals("M_Product_ID")) {

			if (source == FinishedproductSearch) {
				Finished_M_Product_ID = 0;
				
				lblProductUnitVal.setValue("");
				HS_Code_ID = 0;
				lblHSCodeVal.setValue("");
				
				if (value != null) {
					Finished_M_Product_ID = ((Integer) value).intValue();

					if (Finished_M_Product_ID > 0) {
						MProductExt mp = new MProductExt(Env.getCtx(), Finished_M_Product_ID, null);						
						lblProductUnitVal.setValue("" + mp.getUOMSymbol());
						HS_Code_ID = mp.getCustomsTariffNumber_ID();
						X_T_HSCode hscode = new X_T_HSCode(Env.getCtx(), mp.getCustomsTariffNumber_ID(), null);
						lblHSCodeVal.setValue("" + hscode.getValue() + "_" + hscode.getName());
						C_UOM_ID = mp.getC_UOM_ID();
												
						setFreshData();
					}
				}
			} else {
				if (value != null) {
					checkConsumeList(source, value);
					checkValueAdditionList(source, value);
				}
			}
		}

		if (((String) name).equals("AD_Org_ID")) {
			AD_Org_ID = 0;
			if (value != null) {
				AD_Org_ID = Integer.parseInt(("" + value));
			}
			
			setFreshData();
		}

		if (name.equals("Number")) {
			updateConsume_VA_QtyandPrice(source);
			addTotalPanel();
			enableOK();
		}

	} // vetoableChange

	private void setFreshData() {
		
		clearHeader();
		updateBomAndIOC_Header();
		
		clearExistingViewData();
		totalConsumptionAmt = Env.ZERO;
		totalValueAdditionAmt = Env.ZERO;
		totalFGAmt = Env.ZERO;
		addTotalPanel();
		enableOK();
		
	}

	private void clearExistingViewData() {
		
		for (int i = 0; i < ConsumedproductList.size(); i++) {
			Vector productLine = (Vector) ConsumedproductList.get(i);
			
			WSearchEditor ConsumedproductSearch = (WSearchEditor) productLine.get(0);
			Label uoml = (Label) productLine.get(1);
			WNumberEditor ERPPriceFieldline = (WNumberEditor) productLine.get(2);
			WNumberEditor UnitPriceFieldline = (WNumberEditor) productLine.get(3);
			WNumberEditor ConsumptionQtyFieldline = (WNumberEditor) productLine.get(4);
			WNumberEditor WastageQtyFieldline = (WNumberEditor) productLine.get(5);
			WNumberEditor totalQtyField = (WNumberEditor) productLine.get(6);
			WNumberEditor totalAmtField = (WNumberEditor) productLine.get(7);
			WNumberEditor percentField = (WNumberEditor) productLine.get(9);
			
			ConsumedproductSearch.setValue(null);
			uoml.setValue("");
			ERPPriceFieldline.setValue(null);
			UnitPriceFieldline.setValue(null);
			ConsumptionQtyFieldline.setValue(null);
			WastageQtyFieldline.setValue(null);
			totalQtyField.setValue(null);
			totalAmtField.setValue(null);
			percentField.setValue(null);
		}
		
		for (int i = 0; i < ValueAdditionproductList.size(); i++) {
			Vector productLine = (Vector) ValueAdditionproductList.get(i);
			WSearchEditor ValueAdditionproductSearch = (WSearchEditor) productLine.get(0);
			WNumberEditor ValueAdditionAmountPercentFieldline = (WNumberEditor) productLine.get(1);
			WNumberEditor ValueAdditionPriceFieldline = (WNumberEditor) productLine.get(2);
			
			ValueAdditionproductSearch.setValue(null);
			ValueAdditionAmountPercentFieldline.setValue(null);
			ValueAdditionPriceFieldline.setValue(null);
		}
	}

	private void updateBomAndIOC_Header() {
		bom_ID = 0;
		bomField.removeAllItems();
		KeyNamePair[] bomKeyNamePair = getBOM(Finished_M_Product_ID);
		for (int i = 0; i < bomKeyNamePair.length; i++) {
			bomField.appendItem(bomKeyNamePair[i].getName(), bomKeyNamePair[i]);
		}
		
		T_IOC_ID = 0;
		ExistingIOCField.removeAllItems();
		bomKeyNamePair = null;
		bomKeyNamePair = getExistingIOC(Finished_M_Product_ID, validFrom);
		ExistingIOCField.setMold("select");
		for (int i = 0; i < bomKeyNamePair.length; i++) {
			ExistingIOCField.appendItem(bomKeyNamePair[i].getName(), bomKeyNamePair[i]);
		}
	}

	private int ValueAddition_M_Product_ID = 0;

	private void checkValueAdditionList(Object source, Object value) {

		ValueAddition_M_Product_ID = 0;
		boolean isLast = false;
		int focuspos = -1;
		for (int i = 0; i < ValueAdditionproductList.size(); i++) {
			Vector productLine = (Vector) ValueAdditionproductList.get(i);
			WSearchEditor ValueAdditionproductSearch = (WSearchEditor) productLine.get(0);

			if (source == ValueAdditionproductSearch) {
				// String productID = ""+ValueAdditionproductSearch.getValue();
				ValueAddition_M_Product_ID = Integer.valueOf(value.toString());

				WNumberEditor ValueAdditionAmountPercentFieldline = (WNumberEditor) productLine.get(1);
				WNumberEditor ValueAdditionPriceFieldline = (WNumberEditor) productLine.get(2);

				if (ValueAddition_M_Product_ID > 0) {
					MProductExt mp = new MProductExt(Env.getCtx(), ValueAddition_M_Product_ID, null);

					String sql = "select coalesce (mc.currentcostprice,0)+coalesce(mc.currentcostpricell ,0) from m_cost mc"
							+ " where m_product_id = " + ValueAddition_M_Product_ID
							+ " and m_costelement_id = 1000001 and mc.ad_client_id =  " + AD_Client_ID
							+ " and mc.ad_org_id = " + AD_Org_ID;
					BigDecimal erpPrice = DB.getSQLValueBD(null, sql, new Object[0]);
					productLine.set(4, erpPrice);

					focuspos = i;
				}

				if (i == ValueAdditionproductList.size() - 1) {
					isLast = true;
				}
			}
		}

		if (isLast) {
			add5BlankLineValueAddition();
			addValueAdditionproductLines();
		} else {
			addValueAdditionproductLines();
		}

		updateConsume_VA_QtyandPrice(null);
		addTotalPanel();

		if (focuspos >= 0) {
			Vector productLine = (Vector) ValueAdditionproductList.get(focuspos);
			WNumberEditor ValueAdditionPriceFieldline = (WNumberEditor) productLine.get(2);
			ValueAdditionPriceFieldline.getComponent().setFocus(true);
		}
		focuspos = -1;
	}

	private int Consumed_M_Product_ID = 0;

	private void checkConsumeList(Object source, Object value) {
		Consumed_M_Product_ID = 0;
		boolean isLast = false;
		int focuspos = 0;
		for (int i = 0; i < ConsumedproductList.size(); i++) {
			Vector productLine = (Vector) ConsumedproductList.get(i);
			WSearchEditor ConsumedproductSearch = (WSearchEditor) productLine.get(0);

			if (source == ConsumedproductSearch) {
				// String productID = ""+ConsumedproductSearch.getValue();
				Consumed_M_Product_ID = Integer.valueOf(value.toString());
				Label uoml = (Label) productLine.get(1);
				WNumberEditor ERPPriceFieldline = (WNumberEditor) productLine.get(2);
				WNumberEditor UnitPriceFieldline = (WNumberEditor) productLine.get(3);

				Consumed_M_Product_ID = ((Integer) value).intValue();
				if (Consumed_M_Product_ID > 0) {
					MProductExt mp = new MProductExt(Env.getCtx(), Consumed_M_Product_ID, null);
					uoml.setValue("" + mp.getUOMSymbol());

					String sql = "select coalesce (mc.currentcostprice,0)+coalesce(mc.currentcostpricell ,0) from m_cost mc"
							+ " where m_product_id = " + Consumed_M_Product_ID
							+ " and m_costelement_id = 1000001 and mc.ad_client_id =  " + AD_Client_ID
							+ " and mc.ad_org_id = " + AD_Org_ID;
					BigDecimal erpPrice = DB.getSQLValueBD(null, sql, new Object[0]);
					if (erpPrice == null)
						erpPrice = Env.ZERO;
					ERPPriceFieldline.setValue("" + erpPrice);
					UnitPriceFieldline.setValue("" + erpPrice);

					focuspos = i;
				}

				if (i == ConsumedproductList.size() - 1) {
					isLast = true;
				}
				
				
				if(Consumed_M_Product_ID > 0) {
					MProductExt product = new MProductExt(Env.getCtx(), Consumed_M_Product_ID, null);
					WNumberEditor ConsumptionQtyFieldline = (WNumberEditor) productLine.get(4);
					WNumberEditor WastageQtyFieldline = (WNumberEditor) productLine.get(5);
					WNumberEditor totalAmtField = (WNumberEditor) productLine.get(7);
					WNumberEditor percentField = (WNumberEditor) productLine.get(9);
					if(product.isItem()) { //item
						totalAmtField.setReadWrite(false);						
					}else { //service/asset/expense					
						ConsumptionQtyFieldline.setReadWrite(false);
					    percentField.setReadWrite(false);
					    WastageQtyFieldline.setReadWrite(false);
					}
				}
			}
		}

		if (isLast) {
			add5BlankLineConsumption();
			addConsumedProductLines();
		} else {
			addConsumedProductLines();
		}

		updateConsume_VA_QtyandPrice(null);
		addTotalPanel();

		if (focuspos >= 0) {
			Vector productLine = (Vector) ConsumedproductList.get(focuspos);
			WNumberEditor ConsumptionQtyFieldline = (WNumberEditor) productLine.get(4);
			ConsumptionQtyFieldline.getComponent().setFocus(true);
		}
		focuspos = -1;
	}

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

		Timestamp DateTrx = (Timestamp) submissiondateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";

		}
		return isPeriodOpen;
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
	
	private void addConsumeAndValueExpensesFromBOM() {
		dispose();
		BOMproductList.clear();
		// pick from BOM
		String sql = "select" + "	ppb2.m_product_id consume_ID"
				+ "	,coalesce((select coalesce (mc.currentcostprice,0)+coalesce(mc.currentcostpricell ,0) from m_cost mc"
				+ "		where m_product_id = ppb2.m_product_id and m_costelement_id = 1000001 and mc.ad_client_id =  "
				+ AD_Client_ID + "		and mc.ad_org_id = " + AD_Org_ID + "),0) ucost, ppb2.qtybom " + " from"
				+ "	pp_product_bom ppb"
				+ "	join pp_product_bomline ppb2 on (ppb2.pp_product_bom_id = ppb.pp_product_bom_id )" + " where"
				+ "	ppb.pp_product_bom_ID = " + bom_ID
				+" order by ppb2.line"
				+ "  ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector bline = new Vector();
				bline.add(rs.getInt(1));
				bline.add(rs.getBigDecimal(2));
				bline.add(rs.getBigDecimal(3));
				BOMproductList.add(bline);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		// filter & create data list
		int material_M_Product_ID = 0;
		MProduct mp = null;
		BigDecimal pcost = Env.ZERO;
		BigDecimal pQty = Env.ZERO;
		for (int i = 0; i < BOMproductList.size(); i++) {
			Vector bomline = (Vector) BOMproductList.get(i);
			material_M_Product_ID = (Integer) bomline.get(0);
			mp = new MProduct(Env.getCtx(), material_M_Product_ID, null);
			pcost = (BigDecimal) bomline.get(1);
			pQty = (BigDecimal) bomline.get(2);

			if (mp.get_ValueAsBoolean("IsValueAddition")) {

				WNumberEditor ValueAdditionPriceFieldline = new WNumberEditor();
				ValueAdditionPriceFieldline.setValue(pcost.multiply(pQty));

				WNumberEditor ValueAdditionAmountPercentFieldline = new WNumberEditor();

				WSearchEditor ValueAdditionproductSearch = new WSearchEditor("M_Product_ID", true, false, true,
						lookupProductService);
				ValueAdditionproductSearch.addValueChangeListener(this);
				ValueAdditionproductSearch.setValue("" + material_M_Product_ID);

				Vector line = new Vector();
				line.add(ValueAdditionproductSearch);
				line.add(ValueAdditionAmountPercentFieldline);
				line.add(ValueAdditionPriceFieldline);
				line.add(0); // lineID 3
				line.add(pcost); // pcost 4
				ValueAdditionproductList.add(line);

			} else {

				WNumberEditor ERPPriceFieldline = new WNumberEditor();
				WNumberEditor UnitPriceFieldline = new WNumberEditor();
				WNumberEditor ConsumptionQtyFieldline = new WNumberEditor();
				WNumberEditor WastageQtyFieldline = new WNumberEditor();
				WNumberEditor totalQtyField = new WNumberEditor();
				WNumberEditor totalAmtField = new WNumberEditor();

				ERPPriceFieldline.setValue(pcost);
				UnitPriceFieldline.setValue(pcost);
				ConsumptionQtyFieldline.setValue(pQty);
				WastageQtyFieldline.setValue(Env.ZERO);

				WSearchEditor ConsumedproductSearch = new WSearchEditor("M_Product_ID", true, false, true,
						lookupProductAll);
				ConsumedproductSearch.addValueChangeListener(this);
				ConsumedproductSearch.setValue("" + material_M_Product_ID);

				WNumberEditor percentField = new WNumberEditor();
								
				Label uomL = new Label(mp.getUOMSymbol());

				
				Vector line = new Vector();
				line.add(ConsumedproductSearch);
				line.add(uomL);
				line.add(ERPPriceFieldline);
				line.add(UnitPriceFieldline);
				line.add(ConsumptionQtyFieldline);
				line.add(WastageQtyFieldline);
				line.add(totalQtyField);
				line.add(totalAmtField);
				line.add(0); // lineID 8
				line.add(percentField); // 9
				ConsumedproductList.add(line);
			}
		}

		add5BlankLineConsumption();
		add5BlankLineValueAddition();
	}

}
