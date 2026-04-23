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
import java.util.Date;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.LayoutUtils;
import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListModelTable;
import org.adempiere.webui.component.ListboxFactory;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.WListbox;
import org.adempiere.webui.component.Window;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.event.WTableModelEvent;
import org.adempiere.webui.event.WTableModelListener;
import org.adempiere.webui.panel.WAttachment;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.minigrid.ColumnInfo;
import org.compiere.minigrid.IDColumn;
import org.compiere.minigrid.IMiniTable;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MBPartner;
import org.compiere.model.MBPartnerLocation;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MLocation;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MPayment;
import org.compiere.model.MProduct;
import org.compiere.model.MRequisition;
import org.compiere.model.MRfQ;
import org.compiere.model.MRfQLine;
import org.compiere.model.MRfQResponse;
import org.compiere.model.MRfQResponseLine;
import org.compiere.model.MRfQResponseLineQty;
import org.compiere.model.MTable;
import org.compiere.model.MUser;
import org.sysnova.model.MRfQResponseLineExt;
import org.sysnova.model.MRfQResponseLineQtyExt;
import org.sysnova.model.X_T_WinnerHistory;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.wf.MWFActivity;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Borderlayout;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Center;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.North;
import org.zkoss.zul.South;
import org.zkoss.zul.Hbox;

/**
 * Display Product Attribute Instance Info
 *
 * @author Jorg Janke
 * @version $Id: PAttributeInstance.java,v 1.3 2006/07/30 00:51:27 jjanke Exp $
 */
public class WMBViewResponseLineForSelectWinner extends Window
		implements EventListener<Event>, WTableModelListener, ValueChangeListener {
	/**
	 * 
	 */
	private static final long serialVersionUID = -4052029122256207113L;

	/**
	 * Constructor
	 * 
	 * @param title          title
	 * @param M_Warehouse_ID warehouse key name pair
	 * @param M_Locator_ID   locator
	 * @param M_Product_ID   product key name pair
	 * @param C_BPartner_ID  bp
	 */
	public WMBViewResponseLineForSelectWinner(int RFQ_ID, String title, int WindowNo) {
		super();

		if (RFQ_ID > 0) {

			MRfQ rfq = new MRfQ(Env.getCtx(), RFQ_ID, null);
			title = title + "; RFQ: " + rfq.getDocumentNo();
		}

		this.setTitle(title);
		this.setBorder("normal");
		this.setSizable(true);
		this.setMaximizable(true);
		m_WindowNo = WindowNo;

		// ZKUpdateUtil.setWindowWidthX(this, 2000);
		// ZKUpdateUtil.setWindowHeightX(this, 550);

		ZKUpdateUtil.setWidth(this, "98%");
		ZKUpdateUtil.setHeight(this, "95%");

		this.setSclass("pattribute-instance-dialog");

		init(RFQ_ID);
		AEnv.showCenterScreen(this);
	} // PAttributeInstance

	/**
	 * Initialization
	 * 
	 * @param M_Warehouse_ID wh
	 * @param M_Locator_ID   loc
	 * @param M_Product_ID   product
	 * @param C_BPartner_ID  partner
	 */
	private void init(int RFQ_ID) {
		log.info("RFQ_ID=" + RFQ_ID);

		m_RFQ_ID = RFQ_ID;
		try {
			init();
			// dynInit(RFQ_ID);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init

	private Borderlayout mainLayout = new Borderlayout();
	private Panel northPanel = new Panel();
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Checkbox showAll = new Checkbox();
	//
	// private WListbox m_table = new WListbox();
	private WListbox m_table = ListboxFactory.newDataTable();

	// Parameter
	private int m_M_Warehouse_ID;
	private int m_M_Locator_ID;
	private int m_M_Product_ID;
	private int m_RFQ_ID;
	//
	private int m_M_AttributeSetInstance_ID = -1;
	private String m_M_AttributeSetInstanceName = null;
	private String m_sql;
	/** Logger */
	private static final CLogger log = CLogger.getCLogger(WMBViewResponseLineForSelectWinner.class);

	private Panel invoicePanel = new Panel();
	private Borderlayout invoiceLayout = new Borderlayout();
	private Label invoiceLabel = new Label();
	private WListbox m_table2 = ListboxFactory.newDataTable();
	private int m_WindowNo;
	DecimalFormat df = new DecimalFormat("#,###.##");

	/**
	 * Static Init
	 * 
	 * @throws Exception
	 */
	private void init() throws Exception {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();

			createMainPanel();

			addHistoryLine(); // ================Ayesha for CrMemo
			addResponseLines();

			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}

	} // jbInit

	private ArrayList CrMemoList = new ArrayList();
	Panel HeaderPanel1 = new Panel();
	Grid entryPanelLayout1 = new Grid();
	Rows productRows2 = entryPanelLayout1.newRows();
	Row productColRow2 = null;
	int AD_User_ID = 0;

	private void addHistoryLine() {
		if (rcvCrMemoColRow != null) {
			rcvCrMemoColRow.getChildren().clear();
		}
		if (rcvCrMemoRows != null) {
			rcvCrMemoRows.getChildren().clear();
		}
		if (rcvCrMemoListPanel != null) {
			rcvCrMemoListPanel.getChildren().clear();
		}

		if (productRows2 != null) {
			productRows2.getChildren().clear();
		}

		CrMemoList.clear();

		rcvCrMemoColRow = productRows2.newRow();
		rcvCrMemoColRow.setStyle("background:#F5F5F5");

		Label t = new Label("Create Date and Time");
		t.setStyle("font-weight:bold");
		rcvCrMemoColRow.appendCellChild(t, 4);

		t = new Label("User");
		t.setStyle("font-weight:bold");
		rcvCrMemoColRow.appendCellChild(t, 3);

		t = new Label("Supplier");
		t.setStyle("font-weight:bold");
		rcvCrMemoColRow.appendCellChild(t, 3);

		t = new Label("Product");
		t.setStyle("font-weight:bold");
		rcvCrMemoColRow.appendCellChild(t, 3);

		t = new Label("Quoted Qty");
		t.setStyle("font-weight:bold");
		rcvCrMemoColRow.appendCellChild(t, 2);

		t = new Label("Quoted Price");
		t.setStyle("font-weight:bold");
		rcvCrMemoColRow.appendCellChild(t, 2);

		t = new Label("Negotiate Price");
		t.setStyle("font-weight:bold");
		rcvCrMemoColRow.appendCellChild(t, 2);

		t = new Label("Rank");
		t.setStyle("font-weight:bold");
		rcvCrMemoColRow.appendCellChild(t, 2);

		t = new Label("Winner");
		t.setStyle("font-weight:bold");
		rcvCrMemoColRow.appendCellChild(t, 2);

		t = new Label("Comment");
		t.setStyle("font-weight:bold");
		rcvCrMemoColRow.appendCellChild(t, 2);

		grpCrMemo.getChildren().clear();

		// ========for extra panel
		HeaderPanel1.getChildren().clear();
		HeaderPanel1.appendChild(entryPanelLayout1);
		HeaderPanel1.setStyle("height:32px;width:99.5%;");
		grpCrMemo.appendChild(HeaderPanel1);
		// end

		grpCrMemo.appendChild(rcvCrMemoListPanel);
		rcvCrMemoListPanel.setStyle("height:80%; width:100%; overflow:auto");
		rcvCrMemoListPanel.appendChild(rcvCrMemoLayout);

		String title1 = "History";
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), title1));
		grpCrMemo.appendChild(title);

		CrMemoList = getCrMemo(m_RFQ_ID);

		for (int i = 0; i < CrMemoList.size(); i++) {
			Vector line = (Vector) CrMemoList.get(i);
			addDisplayCrMemo(line);
		}

	}

	private void addDisplayCrMemo(Vector line) {

		DateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy HH:mm:ss a");

		String user = "" + line.get(0);
		String supplier = "" + line.get(1);
		String product = "" + line.get(2);
		Timestamp datetrx = (Timestamp) line.get(3);
		String qq = "" + line.get(4);
		String qp = "" + line.get(5);
		String np = "" + line.get(6);
		String rank = "" + line.get(7);
		String cmmnt = "" + line.get(8);

		rcvCrMemoColRow = rcvCrMemoRows.newRow();

		Label t = new Label("" + dateFormat.format(datetrx));

		if (user.isEmpty()) {
			t.setValue("");
		}
		rcvCrMemoColRow.appendCellChild(t, 4);

		t = new Label(user);
		rcvCrMemoColRow.appendCellChild(t, 3);

		t = new Label(supplier);
		rcvCrMemoColRow.appendCellChild(t, 3);

		t = new Label(product);
		rcvCrMemoColRow.appendCellChild(t, 3);

		t = new Label(qq);
		rcvCrMemoColRow.appendCellChild(t.rightAlign(), 2);

		t = new Label(qp);
		rcvCrMemoColRow.appendCellChild(t.rightAlign(), 2);

		t = new Label(np);
		rcvCrMemoColRow.appendCellChild(t.rightAlign(), 2);

		t = new Label(rank);
		rcvCrMemoColRow.appendCellChild(t.rightAlign(), 2);

		Checkbox cb = new Checkbox();
		cb.setSelected(true);
		cb.setEnabled(false);
		cb.addActionListener(this);
		rcvCrMemoColRow.appendCellChild(cb, 2);

		if (cmmnt == null || cmmnt.equals("null"))
			cmmnt = "";

		t = new Label(cmmnt);
		rcvCrMemoColRow.appendCellChild(t, 2);

	}

	private ArrayList getCrMemo(int rfq_ID) {

		ArrayList data = new ArrayList();
		ArrayList filterData = new ArrayList();

		int sl = 1;
		StringBuilder sql = new StringBuilder("select (case when au.c_bpartner_id > 0 \n"
				+ "  		then (select cb.name from c_bpartner cb where cb.c_bpartner_ID = au.c_bpartner_id )\n"
				+ "  		else au.name end) usrname , cb.name bp , mp.name, DateTrx \n"
				+ " ,reslq.QuotationQty, coalesce( tw.PriceActual,reslq.PriceActual), coalesce(tw.Price,reslq.Price) ,Ranking,  tw.description "
				+ " from t_winnerhistory tw \n" + " join c_bpartner cb on(cb.c_bpartner_id = tw.c_bpartner_id)\n"
				+ " join m_product mp on(mp.m_product_id = tw.m_product_id)\n"
				+ " join ad_user au on(au.ad_user_id =tw.ad_user_id)\n"
				//+ " join c_bpartner cb2 on(cb2.c_bpartner_id = au.c_bpartner_id)"
				+ " join c_rfqresponselineqty reslq on(tw.c_rfqresponseline_id=reslq.c_rfqresponseline_id)\n"
				+ " where tw.C_RfQ_ID =  " + rfq_ID
				// + " and tw.ad_user_ID != " + AD_User_ID
				+ " order by DateTrx, usrname, cb.name ");

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			sl = 1;
			int sl1 = 1;

			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getString(1)); // 0
				line.add(rs.getString(2)); // 0
				line.add(rs.getString(3)); // 0
				line.add(rs.getTimestamp(4)); // 0
				line.add(rs.getString(5)); // 0
				line.add(df.format(rs.getBigDecimal(6))); // 9
				line.add(df.format(rs.getBigDecimal(7))); // 10
				line.add(rs.getString(8)); // 0
				line.add(rs.getString(9)); // 0

				filterData.add(line);

				sl = sl + 1;
			}
		} catch (SQLException e) {
			System.out.println(e.getMessage());
		} finally {
			DB.close(rs, pstmt);
		}

		data.clear();
		// ==================filter data
		for (int i = 0; i < filterData.size(); i++) {
			Vector line = (Vector) filterData.get(i);

			String Username = (String) line.get(0);

			if (i + 1 < filterData.size()) {

				Vector nline = (Vector) filterData.get(i + 1);
				String nextUsername = (String) line.get(0);

				if (Username.equals(nextUsername)) {
					// ===========remove same rec
					if (i != 0) {

						Vector pline = (Vector) filterData.get(i - 1);
						String prevUsername = (String) pline.get(0);

						if (Username.equals(prevUsername)) {
							line.set(0, "");
						}
					}
					data.add(line);

				} else {
					if (i != 0) {

						Vector pline = (Vector) filterData.get(i - 1);
						String prevUsername = (String) pline.get(0);

						if (Username.equals(prevUsername)) {
							line.set(0, "");
						}
					}

					data.add(line);
				}

			} else {
				// System.out.println("c response_ID "+ response_ID+" i "+i);

				if (i != 0) {

					Vector pline = (Vector) filterData.get(i - 1);
					String prevUsername = (String) pline.get(0);

					if (Username.equals(prevUsername)) {
						line.set(0, "");
					}
				}
				data.add(line);
			}
		}

		// end

		return data;
	}

	private ArrayList payList = new ArrayList();
	private ArrayList rowList = new ArrayList();

	Panel HeaderPanel = new Panel();
	Grid entryPanelLayout = new Grid();
	Rows productRows1 = entryPanelLayout.newRows();
	Row productColRow1 = null;

	ArrayList productpricelist = new ArrayList();

	public void addResponseLines() {

		if (rcvProductColRow != null) {
			rcvProductColRow.getChildren().clear();
		}
		if (rcvProductRows != null) {
			rcvProductRows.getChildren().clear();
		}
		if (rcvProductRow != null) {
			rcvProductRow.getChildren().clear();
		}
		if (rcvDataListPanel != null) {
			rcvDataListPanel.getChildren().clear();
		}

		if (productColRow1 != null) {
			productColRow1.getChildren().clear();
		}
		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}

		payList.clear();
		showlblList.clear();
		productpricelist.clear();
		rowList.clear();

		rcvProductColRow = productRows1.newRow();

		rcvProductColRow.setStyle("background:#F5F5F5");

		Label t = new Label("Product");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 3);

		t = new Label("Supplier");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 3);

		t = new Label("Manufacturer");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label("Brand");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label("Origin");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label("RFQ Qty");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label("Available Qty");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label("Quoted Qty");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label("Quoted Price");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label("Negotiate Price");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label("VAT%");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label("Total Value");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label("Rank");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label("Winner");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label("Comment");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 2);
		
		t = new Label("Agreement Date");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label("Attachment");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 2);

		grpReceivePanel.getChildren().clear();

		// ========for extra panel
		HeaderPanel.getChildren().clear();
		HeaderPanel.appendChild(entryPanelLayout);
		HeaderPanel.setStyle("height:32px;width:99.5%;");
		grpReceivePanel.appendChild(HeaderPanel);
		// end

		grpReceivePanel.appendChild(rcvDataListPanel);
		rcvDataListPanel.setStyle("height:92%; width:100%; overflow:auto");
		rcvDataListPanel.appendChild(rcvProductLayout);

		String title1 = "RFQ Response";

		Caption title = new Caption(Msg.getMsg(Env.getCtx(), title1));
		grpReceivePanel.appendChild(title);

		payList = getResponseEntry(m_RFQ_ID);

		for (int i = 0; i < payList.size(); i++) {
			Vector line = (Vector) payList.get(i);
			addDisplay(line);
		}
	}

	private ArrayList showlblList = new ArrayList();

	private void addDisplay(Vector line) {

		String supplier = "" + line.get(1);
		String product = "" + line.get(2);
		String Manufacturer = "" + line.get(3);
		String Brand = "" + line.get(4);
		String Origin = "" + line.get(5);
		String RFQQty = "" + line.get(6);
		String avlQty = "" + line.get(7);
		String qq = "" + line.get(8);
		// String qp = "" + line.get(9);
		// String np = "" + line.get(10);

		WNumberEditor qpf = (WNumberEditor) line.get(9);
		WNumberEditor npf = (WNumberEditor) line.get(10);

		String vat = "" + line.get(11);
		// String tv = "" + line.get(12);
		WNumberEditor tvf = (WNumberEditor) line.get(12);
		String rank = "" + line.get(13);
		Checkbox cb = (Checkbox) line.get(14);
		Textbox cmmnt = (Textbox) line.get(15);
		Object source = (Object) line.get(16);
				
		WDateEditor agreementdateField = (WDateEditor) line.get(20);
		//
		rcvProductColRow = rcvProductRows.newRow();
		rowList.add(rcvProductColRow);

		Label t = new Label(product);
		if (showlblList.contains(product)) {
			t = new Label("");
		} else {
			showlblList.add(product);
		}
		rcvProductColRow.appendCellChild(t, 3);
		//

		t = new Label(supplier);
		rcvProductColRow.appendCellChild(t, 3);

		if (Manufacturer == null || Manufacturer.equals("null"))
			Manufacturer = "";

		t = new Label(Manufacturer);
		rcvProductColRow.appendCellChild(t, 2);

		if (Brand == null || Brand.equals("null"))
			Brand = "";

		t = new Label(Brand);
		rcvProductColRow.appendCellChild(t, 2);

		if (Origin == null || Origin.equals("null"))
			Origin = "";

		t = new Label(Origin);
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label(RFQQty);
		rcvProductColRow.appendCellChild(t.rightAlign(), 2);

		t = new Label(avlQty);
		rcvProductColRow.appendCellChild(t.rightAlign(), 2);

		t = new Label(qq);
		rcvProductColRow.appendCellChild(t.rightAlign(), 2);

		// t = new Label(qp);
		rcvProductColRow.appendCellChild(qpf.getComponent(), 2);

		// t = new Label(np);
		rcvProductColRow.appendCellChild(npf.getComponent(), 2);
		npf.addValueChangeListener(this);

		if (vat == null || vat.equals("null"))
			vat = "";

		t = new Label(vat);
		rcvProductColRow.appendCellChild(t, 2);

		// t = new Label(tv);
		rcvProductColRow.appendCellChild(tvf.getComponent(), 2);
		tvf.setReadWrite(false);

		t = new Label(rank);
		rcvProductColRow.appendCellChild(t.rightAlign(), 2);

		rcvProductColRow.appendCellChild(cb, 2);
		cb.addActionListener(this);
 		
		rcvProductColRow.appendCellChild(cmmnt, 2);
		ZKUpdateUtil.setWidth(cmmnt, "100%");
		
		rcvProductColRow.appendCellChild(agreementdateField.getComponent(), 2);

		Button button = (Button) source;
		ZKUpdateUtil.setWidth(button, "100%");
		button.setStyle("font-weight:bold;color: green");
		button.addActionListener(this);

		if (supplier.isEmpty()) {
			t = new Label("");
			rcvProductColRow.appendCellChild(t, 2);
		} else {
			rcvProductColRow.appendCellChild(button, 2);
		}

		//
		if(cb.isSelected()) {
			rcvProductColRow.setStyle("background-color: #9FE2BF	 ");
		}

	} // addDisplay

	private ArrayList getResponseEntry(int rfq_ID) {

		m_activity_List.clear();

		int AD_User_ID = Env.getContextAsInt(Env.getCtx(), "#AD_User_ID");
		ArrayList data = new ArrayList();

		ArrayList filterData = new ArrayList();

		int sl = 1;
		StringBuilder sql = new StringBuilder(
				"select resl.c_rfqresponseline_id,reslq.c_rfqresponselineqty_id, res.c_rfqresponse_ID"
						+ ", resl.help ,resl.IsSelectedWinner \n"
						+ ", (select coalesce(AD_Attachment_ID,0) from AD_Attachment where ad_table_ID = "
						+ MRfQResponse.Table_ID + " and record_ID = res.c_rfqresponse_ID ) "
						+ " , (select cr.m_product_id from c_rfqline cr where  cr.c_rfqline_id = resl.c_rfqline_id ) m_product_id "
						+ " from c_rfqresponse res\n"
						+ " join c_rfqresponseline resl on(res.c_rfqresponse_id=resl.c_rfqresponse_id)\n"
						+ " join c_rfqresponselineqty reslq on(resl.c_rfqresponseline_id=reslq.c_rfqresponseline_id)\n"
						+ " where res.c_rfq_id=" + rfq_ID + "" + " order by m_product_id,res.c_bpartner_id " + " ");

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			sl = 1;
			int sl1 = 1;

			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();

				int c_rfqresponseline_id = rs.getInt(1);
				int c_rfqresponselineqty_id = rs.getInt(2);
				int c_rfqresponse_id = rs.getInt(3);
				String comment = rs.getString(4);
				int attch_ID = rs.getInt(6);

				MRfQResponse rfqres = new MRfQResponse(Env.getCtx(), c_rfqresponse_id, null);
				MBPartner bp = new MBPartner(Env.getCtx(), rfqres.getC_BPartner_ID(), null);
				String bplSql = "select c_bpartner_location_id from c_bpartner_location where c_bpartner_id="
						+ bp.getC_BPartner_ID() + "";
				int bpl_loc_id = DB.getSQLValue(null, bplSql);
				MBPartnerLocation bpl = new MBPartnerLocation(Env.getCtx(), bpl_loc_id, null);
				MLocation loc = new MLocation(Env.getCtx(), bpl.getC_Location_ID(), null);
				// System.out.println(bpl.getName());

				MRfQResponseLineExt rfqresl = new MRfQResponseLineExt(Env.getCtx(), c_rfqresponseline_id, null);
				MRfQResponseLineQtyExt rfqreslq = new MRfQResponseLineQtyExt(Env.getCtx(), c_rfqresponselineqty_id,
						null);
				MRfQLine rfql = new MRfQLine(Env.getCtx(), rfqresl.getC_RfQLine_ID(), null);
				MProduct prod = new MProduct(Env.getCtx(), rfql.getM_Product_ID(), null);

				line.add(sl); // 0
				line.add(bp.getName()); // 1
				line.add(prod.getName()); // 2
				line.add(rfqreslq.getManufacturer()); // 3
				line.add(rfqreslq.getBrand()); // 4
				line.add(rfqreslq.getOrigin()); // 5
				line.add(rfqreslq.getRFQQty()); // 6
				line.add(rfqreslq.getQtyAvailable()); // 7
				line.add(rfqreslq.getQuotationQty()); // 8
				WNumberEditor qpf = new WNumberEditor("qpriceField", false, false, true, DisplayType.Amount, "");
				qpf.setValue("" + rfqreslq.getPriceActual());
				line.add(qpf); // 9
				// line.add(df.format(rfqreslq.getPriceActual())); // 9
				WNumberEditor npf = new WNumberEditor("npriceField", false, false, true, DisplayType.Amount, "");
				npf.setValue("" + rfqreslq.getPrice());
				line.add(npf); // 10
				// line.add(df.format(rfqreslq.getPrice())); // 10
				line.add(rfqreslq.getC_Tax().getName()); // 11
				WNumberEditor tff = new WNumberEditor("tpriceField", false, false, true, DisplayType.Amount, "");
				tff.setValue("" + rfqreslq.getTotalAmt());
				line.add(tff); // 12
				// line.add(df.format(rfqreslq.getTotalAmt())); // 12
				line.add(rfqreslq.getRanking()); // ranking //13

				Checkbox cb = new Checkbox();
				cb.setSelected(false);
				cb.setEnabled(true);
				cb.addActionListener(this);

				if (rfqresl.isSelectedWinner()) {
					cb.setSelected(true);
				}
				line.add(cb); // 14

				Textbox commentbox = new Textbox();

				if (comment != null) {

				} else {
					comment = "";
				}
				commentbox.setValue("" + comment);
				line.add(commentbox); // 15 ///line.add(comment); //15

				Button attachment = new Button("View");
				if (attch_ID > 0) {
					attachment.setEnabled(true);
				} else {
					attachment.setEnabled(false);
				}
				line.add(attachment); // 16

				line.add(c_rfqresponseline_id); // 17
				line.add(c_rfqresponse_id); // 18
				line.add(c_rfqresponselineqty_id); // 19
				
				WDateEditor agreementdateField = new WDateEditor();
				agreementdateField.setValue(rfqresl.getValidTo());
				line.add(agreementdateField); // 20

				filterData.add(line);

				sl = sl + 1;

				m_activity_List.add(c_rfqresponseline_id);

				//
				if (cb.isSelected()) {
					if (productlist.contains(prod.getName())) {
					} else {
						productlist.add(prod.getName());
					}
				}
				//
			}
		} catch (SQLException e) {
			System.out.println(e.getMessage());
		} finally {
			DB.close(rs, pstmt);
		}

		return filterData;
	}

	private ArrayList m_selectionList = new ArrayList();
	private Groupbox grpSelectionPanel = new Groupbox();

	private Groupbox grpReceivePanel = new Groupbox();
	Grid rcvProductLayout = new Grid();
	Rows rcvProductRows = rcvProductLayout.newRows();
	Row rcvProductRow = null;
	Row rcvProductColRow = null;
	Panel rcvDataListPanel = new Panel();

	private Groupbox grpCrMemo = new Groupbox();
	Grid rcvCrMemoLayout = new Grid();
	Rows rcvCrMemoRows = rcvCrMemoLayout.newRows();
	Row rcvCrMemoColRow = null;
	Panel rcvCrMemoListPanel = new Panel();

	private void createMainPanel() {
		this.getChildren().clear();

		m_selectionList.clear();

		grpReceivePanel
				.setStyle("height:60%; width:100%;top:0%;  position:absolute; background:#FDF5E6 ;overflow:auto");
		this.appendChild(grpReceivePanel);

		Caption cp = new Caption("History");
		grpCrMemo.setStyle("height:34%; width:100%;top:61%;  position:absolute; background:#F5F5F5 ;overflow:auto");
		this.appendChild(grpCrMemo);
		grpCrMemo.appendChild(cp);

		confirmPanel.setStyle("height:30px; width:12.5%;top:95%; position:absolute; right:2%;overflow:auto");
		this.appendChild(confirmPanel);
		this.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);

	} // createMainPanel

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		df.setMinimumFractionDigits(2);
		df.setMaximumFractionDigits(2);
		AD_User_ID = Env.getContextAsInt(Env.getCtx(), "#AD_User_ID");

	} // dynParameter

	/** Table Column Layout Info */
	private static ColumnInfo[] s_layout = new ColumnInfo[] {
			new ColumnInfo(" ", "s.M_AttributeSetInstance_ID", IDColumn.class),
			new ColumnInfo(Msg.translate(Env.getCtx(), "Description"), "asi.Description", String.class),
			new ColumnInfo(Msg.translate(Env.getCtx(), "Lot"), "asi.Lot", String.class),
			new ColumnInfo(Msg.translate(Env.getCtx(), "SerNo"), "asi.SerNo", String.class),
			new ColumnInfo(Msg.translate(Env.getCtx(), "GuaranteeDate"), "asi.GuaranteeDate", Timestamp.class),
			new ColumnInfo(Msg.translate(Env.getCtx(), "M_Locator_ID"), "l.Value", KeyNamePair.class, "s.M_Locator_ID"),
			new ColumnInfo(Msg.translate(Env.getCtx(), "QtyAvailable"), "SUM(s.QtyOnHand - s.QtyReserved)",
					Double.class),
			new ColumnInfo(Msg.translate(Env.getCtx(), "QtyOnHand"), "SUM(s.QtyOnHand)", Double.class),
			new ColumnInfo(Msg.translate(Env.getCtx(), "QtyReserved"), "SUM(s.QtyReserved)", Double.class),
			new ColumnInfo(Msg.translate(Env.getCtx(), "QtyOrdered"), "SUM(s.QtyOrdered)", Double.class),
			// See RV_Storage
			new ColumnInfo(Msg.translate(Env.getCtx(), "GoodForDays"),
					"(daysbetween(asi.GuaranteeDate, getDate()))-p.GuaranteeDaysMin", Integer.class, true, true, null),
			new ColumnInfo(Msg.translate(Env.getCtx(), "ShelfLifeDays"), "daysbetween(asi.GuaranteeDate, getDate())",
					Integer.class),
			new ColumnInfo(Msg.translate(Env.getCtx(), "ShelfLifeRemainingPct"),
					"CASE WHEN p.GuaranteeDays > 0 THEN TRUNC(((daysbetween(asi.GuaranteeDate, getDate()))/p.GuaranteeDays)*100) ELSE 0 END",
					Integer.class), };
	/** From Clause */
	private static String s_sqlFrom = "M_Storage s" + " INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"
			+ " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
			+ " LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID)";
	/** Where Clause */
	private static String s_sqlWhere = "s.M_Product_ID=? AND l.M_Warehouse_ID=?";
	private static String s_sqlWhereWithoutWarehouse = " s.M_Product_ID=?";

	private String m_sqlNonZero = " AND (s.QtyOnHand<>0 OR s.QtyReserved<>0 OR s.QtyOrdered<>0)";
	private String m_sqlMinLife = "";


	private void updateResponseLine() {
		int pRows = m_table.getRowCount();
		ArrayList<Integer> paymentList = new ArrayList<Integer>(pRows);

		BigDecimal paymentAppliedAmt = Env.ZERO;
		for (int i = 0; i < pRows; i++) {
			// if (((Boolean)m_table.getValueAt(i, 0)).booleanValue())
			// {
			int loc = (Integer) m_table.getValueAt(i, 0);
			int resonseline_ID = (Integer) m_activity_List.get(loc - 1);
			// Textbox commentbox = (Textbox) m_table.getValueAt(i, 9);

			MRfQResponseLine line = new MRfQResponseLine(Env.getCtx(), resonseline_ID, null);
			// if(line.isSelectedWinnerRecommend()) {
			// m_table.setValueAt(true,i,13);
			// }
			if (line.isSelectedWinner()) {
				m_table.setValueAt(true, i, 13);
			}
			if (line.getHelp() != null) {
				// commentbox.setValue(line.getHelp());
				// m_table.setValueAt(commentbox,i,9);
			}

			// }
		}

	}

	public void setPaymentColumnClass(IMiniTable paymentTable) {
		int i = 0;
		paymentTable.setColumnClass(i++, String.class, true); // 0
		paymentTable.setColumnClass(i++, String.class, true); // 3
		paymentTable.setColumnClass(i++, String.class, true); // 4
		paymentTable.setColumnClass(i++, String.class, true); // 5
		paymentTable.setColumnClass(i++, String.class, true); // 6
		paymentTable.setColumnClass(i++, String.class, true); // 7
		paymentTable.setColumnClass(i++, String.class, true); // 10
		paymentTable.setColumnClass(i++, String.class, true); // 11
		paymentTable.setColumnClass(i++, String.class, true); // 12
		paymentTable.setColumnClass(i++, String.class, true); // 12
		paymentTable.setColumnClass(i++, String.class, true); // 12
		paymentTable.setColumnClass(i++, String.class, true); // 12
		paymentTable.setColumnClass(i++, String.class, true); // 12
		paymentTable.setColumnClass(i++, Boolean.class, false); // 8-Selection
		paymentTable.setColumnClass(i++, String.class, false); // 9-Selection

	}

	public void setPaymentColumnClass2(IMiniTable paymentTable) {
		int i = 0;
		paymentTable.setColumnClass(i++, String.class, true); // 0
		paymentTable.setColumnClass(i++, String.class, true); // 3
		paymentTable.setColumnClass(i++, String.class, true); // 4
		paymentTable.setColumnClass(i++, String.class, true); // 5
		paymentTable.setColumnClass(i++, String.class, true); // 6
		paymentTable.setColumnClass(i++, String.class, true); // 7
		paymentTable.setColumnClass(i++, String.class, true); // 10
		paymentTable.setColumnClass(i++, String.class, true); // 11
		paymentTable.setColumnClass(i++, String.class, true); // 12
		paymentTable.setColumnClass(i++, String.class, true); // 12
		paymentTable.setColumnClass(i++, String.class, true); // 12
		paymentTable.setColumnClass(i++, String.class, true); // 12
		paymentTable.setColumnClass(i++, String.class, true); // 12
		paymentTable.setColumnClass(i++, Boolean.class, false); // 8-Selection
		paymentTable.setColumnClass(i++, String.class, false); // 9-Selection

	}

	private ArrayList m_activity_List = new ArrayList();

	public Vector<String> getPaymentColumnNames() {
		// Header Info
		Vector<String> columnNames = new Vector<String>();
		columnNames.add("SL No");
		columnNames.add("Supplier         ");
		columnNames.add("Product             ");
		columnNames.add("Manufacturer    ");
		columnNames.add("Brand                 ");
		columnNames.add("Origin");
		columnNames.add("RFQ Qty");
		columnNames.add("Available Qty");
		columnNames.add("Quoted Qty");
		columnNames.add("Quoted Price");
		columnNames.add("VAT%");
		columnNames.add("Total Value");
		columnNames.add("Rank");
		columnNames.add("Winner");
		columnNames.add("Comment");

		return columnNames;
	}

	/**
	 * Refresh Query
	 */
	private void refresh() {

	} // refresh

	public void onEvent(Event e) throws Exception {
		if (e.getTarget() instanceof Button) {
			// System.out.println("Button "+e.getTarget());

			for (int i = 0; i < payList.size(); i++) {
				Vector line = (Vector) payList.get(i);

				Object source = (Object) line.get(16);
				if (source == e.getTarget()) {
					int response_ID = (Integer) line.get(18);

					int AD_Table_ID = MRfQResponse.Table_ID;
					int AD_Attachment_ID = 0;
					WAttachment viewAttach = new WAttachment(m_WindowNo, AD_Attachment_ID, AD_Table_ID, response_ID,
							null);
					this.appendChild(viewAttach);
					LayoutUtils.openOverlappedWindow(this, viewAttach, "middle_center");

				}
			}

			if (e.getTarget().getId().equals("Ok")) {
				boolean ischeck = ischeck();

				if (ischeck)
					record_save();
			} else if (e.getTarget().getId().equals("Cancel")) {
				onCancel();
			}
		} else if (e.getTarget() == showAll) {
			refresh();
		} else if (e.getTarget() == m_table) {
			// enableButtons();
		} else if (e.getTarget() instanceof Checkbox) {
			checkWinnerSelection(e.getTarget());
		}
	} // actionPerformed

	ArrayList productlist = new ArrayList();

	private boolean checkWinnerSelection(Component component) {

		for (int i = 0; i < payList.size(); i++) {
			Vector line2 = (Vector) payList.get(i);
			Checkbox cb = (Checkbox) line2.get(14);
			String product = "" + line2.get(2);
			Row rcvProductColRow1 = (Row) rowList.get(i);
			if (component == cb) {

				if (cb.isSelected()) {
					rcvProductColRow1.setStyle("background-color: #9FE2BF	 ");
					if (productlist.contains(product)) {
						//cb.setSelected(false);
						//FDialog.error(0, this, "Error", "Winner already selected" + " \n product: " + product);
						//return false;
					} else {
						productlist.add(product);
					}
				} else {
					productlist.remove(product);
					rcvProductColRow1.setStyle(" ");
				}
			}
		}
		return true;
	}

	private boolean ischeck() {

		for (int i = 0; i < payList.size(); i++) {
			Vector line = (Vector) payList.get(i);
			int response_ID = (Integer) line.get(18);
			Checkbox cb = (Checkbox) line.get(14);
			Textbox cmmnt = (Textbox) line.get(15);
			String comment = "" + cmmnt.getValue();
			String supplier = "" + line.get(1);
			String product = "" + line.get(2);

			if (cb.isSelected()) {
				if (comment == null) {
					FDialog.error(0, this, "Error",
							"comment not found" + " \n supplier: " + supplier + " \n product: " + product);
					return false;
				}
				if (comment.isEmpty()) {
					FDialog.error(0, this, "Error",
							"comment not found" + " \n supplier: " + supplier + " \n product: " + product);
					return false;
				}
			}
		}

		return true;
	}

	private boolean ischeck_p() {

		int pRows = m_table.getRowCount();
		ArrayList<Integer> paymentList = new ArrayList<Integer>(pRows);

		BigDecimal paymentAppliedAmt = Env.ZERO;
		for (int i = 0; i < pRows; i++) {
			if (((Boolean) m_table.getValueAt(i, 13)).booleanValue()) {
				int loc = (Integer) m_table.getValueAt(i, 0);
				int resonseline_ID = (Integer) m_activity_List.get(loc - 1);
				String comment = (String) m_table.getValueAt(i, 14);

				System.out.println("commentbox " + comment);

				if (comment == null) {

					FDialog.error(0, this, "Error", "comment not found");
					return false;
				}
				if (comment.isEmpty()) {

					FDialog.error(0, this, "Error", "comment not found");
					return false;
				}
			}
		}

		return true;
	}

	Trx trx = null;

	private void record_save() {
		try {
			int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
			// MDocType doc=new MDocType(Env.getCtx(),C_DocType_ID,null);
			boolean IsReceipt = false;

			Savepoint sp1 = null;
			Boolean isCommit = true;
			String info = "";
			String paymentDocNo_str_All = "";
			String trxName = Trx.createTrxName("WinnerSelection");
			Trx localTrx = Trx.get(trxName, true);
			localTrx.setDisplayName(getClass().getName() + "_onSave");
			try {

				for (int i = 0; i < payList.size(); i++) {
					Vector line2 = (Vector) payList.get(i);
					int response_ID = (Integer) line2.get(18);
					int responseline_ID = (Integer) line2.get(17);
					Checkbox cb = (Checkbox) line2.get(14);
					Textbox cmmnt = (Textbox) line2.get(15);
					String comment = "" + cmmnt.getValue();
					String supplier = "" + line2.get(1);
					String product = "" + line2.get(2);
					
					//
					int c_rfqresponselineqty_id = (Integer) line2.get(19);
					MRfQResponseLineQtyExt rfqreslq = new MRfQResponseLineQtyExt(Env.getCtx(), c_rfqresponselineqty_id, localTrx.getTrxName());

					WNumberEditor qpf = (WNumberEditor) line2.get(9);
					WNumberEditor npf = (WNumberEditor) line2.get(10);
					WNumberEditor tvf = (WNumberEditor) line2.get(12);
					
					WDateEditor agreementdateField = (WDateEditor) line2.get(20);
					Timestamp agreementdate = null;
					if(agreementdateField.getValue() != null)
						agreementdate = (Timestamp) agreementdateField.getValue();
					//
					
					BigDecimal qp = Env.ZERO;
					BigDecimal np =Env.ZERO;
							BigDecimal tv =Env.ZERO;
					if(qpf.getValue() != null)
						qp = (BigDecimal) qpf.getValue();
					if(npf.getValue() != null)
						np = (BigDecimal) npf.getValue();
					if(tvf.getValue() != null)
						tv = (BigDecimal) tvf.getValue();
					
					rfqreslq.setPriceActual(qp);
					rfqreslq.setPrice(np);
					rfqreslq.setTotalAmt(tv);
					 
					if (!rfqreslq.save()) {
						isCommit = false;
						info = "MRfQResponseLineQty not saved. [ Product: "+product+"; Supplier : "+supplier+"] ";
					}
					
					//
					
					if (cb.isSelected()) {

						if (isCommit) {
							// update winner response of supervisor
							MRfQResponseLineExt line = new MRfQResponseLineExt(Env.getCtx(), responseline_ID,
									localTrx.getTrxName());
							line.setIsSelectedWinnerRecommend(true);
							line.setIsSelectedWinner(true);
							line.setHelp(comment);
							//agreement date
							line.setValidTo(agreementdate);						
							//						

							if (!line.save()) {
								isCommit = false;
							} else {

								MRfQResponse rfqRes = new MRfQResponse(Env.getCtx(), line.getC_RfQResponse_ID(),
										localTrx.getTrxName());
								MRfQ rfq = new MRfQ(Env.getCtx(), rfqRes.getC_RfQ_ID(), localTrx.getTrxName());
								MRfQLine rfqL = new MRfQLine(Env.getCtx(), line.getC_RfQLine_ID(),
										localTrx.getTrxName());
								MProduct mp = new MProduct(Env.getCtx(), rfqL.getM_Product_ID(), localTrx.getTrxName());

								String sql = " select T_WinnerHistory_ID from T_WinnerHistory " + " where "
										+ " C_RfQ_ID = " + rfq.get_ID() + " and C_RfQLine_ID = " + rfqL.get_ID()
										+ " and C_RfQResponse_ID = " + rfqRes.get_ID() + " and C_RfQResponseLine_ID = "
										+ line.get_ID() + " and C_BPartner_ID = " + rfqRes.getC_BPartner_ID()
										+ " and AD_User_ID = " + Env.getAD_User_ID(Env.getCtx())
										+ " and to_char(DateTrx,'YYYY-MM-DD') = to_char('"
										+ new Timestamp(System.currentTimeMillis()) + "'::date,'YYYY-MM-DD') "
										+ " and M_Product_ID = " + mp.get_ID() + "";

								int T_WinnerHistory_ID = DB.getSQLValue(localTrx.getTrxName(), sql);

								X_T_WinnerHistory wnhistory = new X_T_WinnerHistory(Env.getCtx(), T_WinnerHistory_ID,
										localTrx.getTrxName());

								wnhistory.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
								wnhistory.setM_Product_ID(mp.get_ID());
								wnhistory.setC_RfQ_ID(rfq.get_ID());
								wnhistory.setC_RfQLine_ID(rfqL.get_ID());
								wnhistory.setC_RfQResponse_ID(rfqRes.get_ID());
								wnhistory.setC_RfQResponseLine_ID(line.get_ID());
								wnhistory.setDateTrx(new Timestamp(System.currentTimeMillis()));
								wnhistory.setIsSelectedWinner(true);
								wnhistory.setC_BPartner_ID(rfqRes.getC_BPartner_ID());
								wnhistory.setDescription(comment);
								//
								wnhistory.setPriceActual(qp);
								wnhistory.setPrice(np);
								//

								if (!wnhistory.save()) {
									isCommit = false;
									info = "Winner History not saved.";
								}
							}
							//
						}

					} else {

						if (isCommit) {
							// update winner response of supervisor
							MRfQResponseLineExt line = new MRfQResponseLineExt(Env.getCtx(), responseline_ID,
									localTrx.getTrxName());
							line.setIsSelectedWinner(false);
							line.setIsSelectedWinnerRecommend(false);
							line.setHelp(comment);

							//agreement date
							line.setValidTo(agreementdate);						
							//	
							
							if (!line.save()) {
								isCommit = false;
							}
							//
						}
					}
				}

				if (isCommit) {
					localTrx.commit();
					detach();
				} else {
					localTrx.rollback();
					detach();
				}

			} catch (Exception ex) {
				try {
					/// trx.getConnection().rollback(sp1);
					localTrx.rollback();
					detach();
				} catch (Exception e1) {
					// System.out.println("Excep111"+e1.getMessage());
				}
			} finally {
				localTrx.close();
			}

		} catch (Exception e1) {
			e1.printStackTrace();
			detach();
		} finally {
			if (trx != null) {
				trx.close();
				trx = null;
			}
		}
	}

	private void record_save_p() {
		try {
			int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
			// MDocType doc=new MDocType(Env.getCtx(),C_DocType_ID,null);
			boolean IsReceipt = false;

			Savepoint sp1 = null;
			Boolean isCommit = true;
			String info = "";
			String paymentDocNo_str_All = "";
			String trxName = Trx.createTrxName("WinnerSelection");
			Trx localTrx = Trx.get(trxName, true);
			localTrx.setDisplayName(getClass().getName() + "_onSave");
			try {
				int pRows = m_table.getRowCount();
				ArrayList<Integer> paymentList = new ArrayList<Integer>(pRows);

				BigDecimal paymentAppliedAmt = Env.ZERO;
				for (int i = 0; i < pRows && isCommit; i++) {
					if (((Boolean) m_table.getValueAt(i, 13)).booleanValue()) {
						int loc = (Integer) m_table.getValueAt(i, 0);
						int resonseline_ID = (Integer) m_activity_List.get(loc - 1);
						String comment = (String) m_table.getValueAt(i, 14);

						System.out.println("commentbox " + comment);

						if (isCommit) {
							// update winner response of supervisor
							MRfQResponseLineExt line = new MRfQResponseLineExt(Env.getCtx(), resonseline_ID,
									localTrx.getTrxName());
							line.setIsSelectedWinnerRecommend(true);
							line.setIsSelectedWinner(true);
							line.setHelp(comment);

							if (!line.save()) {
								isCommit = false;
							} else {

								MRfQResponse rfqRes = new MRfQResponse(Env.getCtx(), line.getC_RfQResponse_ID(),
										localTrx.getTrxName());
								MRfQ rfq = new MRfQ(Env.getCtx(), rfqRes.getC_RfQ_ID(), localTrx.getTrxName());
								MRfQLine rfqL = new MRfQLine(Env.getCtx(), line.getC_RfQLine_ID(),
										localTrx.getTrxName());
								MProduct mp = new MProduct(Env.getCtx(), rfqL.getM_Product_ID(), localTrx.getTrxName());

								X_T_WinnerHistory wnhistory = new X_T_WinnerHistory(Env.getCtx(), 0,
										localTrx.getTrxName());

								wnhistory.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
								wnhistory.setM_Product_ID(mp.get_ID());
								wnhistory.setC_RfQ_ID(rfq.get_ID());
								wnhistory.setC_RfQLine_ID(rfqL.get_ID());
								wnhistory.setC_RfQResponse_ID(rfqRes.get_ID());
								wnhistory.setC_RfQResponseLine_ID(line.get_ID());
								wnhistory.setDateTrx(new Timestamp(System.currentTimeMillis()));
								wnhistory.setIsSelectedWinner(true);
								wnhistory.setC_BPartner_ID(rfqRes.getC_BPartner_ID());

								if (!wnhistory.save()) {
									isCommit = false;
									info = "Winner History not saved.";
								}

							}
							//
						}

					} else {

						int loc = (Integer) m_table.getValueAt(i, 0);
						int resonseline_ID = (Integer) m_activity_List.get(loc - 1);
						String comment = (String) m_table.getValueAt(i, 14);

						System.out.println("commentbox " + comment);

						if (isCommit) {
							// update winner response of supervisor
							MRfQResponseLine line = new MRfQResponseLine(Env.getCtx(), resonseline_ID,
									localTrx.getTrxName());
							line.setIsSelectedWinner(false);
							line.setHelp(comment);

							if (!line.save()) {
								isCommit = false;
							}
							//
						}
					}
				}

				if (isCommit) {
					localTrx.commit();
					detach();
				} else {
					localTrx.rollback();
					detach();
				}

			} catch (Exception ex) {
				try {
					/// trx.getConnection().rollback(sp1);
					localTrx.rollback();
					detach();
				} catch (Exception e1) {
					// System.out.println("Excep111"+e1.getMessage());
				}
			} finally {
				localTrx.close();
			}

		} catch (Exception e1) {
			e1.printStackTrace();
			detach();
		} finally {
			if (trx != null) {
				trx.close();
				trx = null;
			}
		}
	}

	private void onCancel() {
		m_M_AttributeSetInstance_ID = -1;
		m_M_AttributeSetInstanceName = null;
		detach();
	}

	/**
	 * Enable/Set Buttons and set ID
	 */
	private void enableButtons() {
		m_M_AttributeSetInstance_ID = -1;
		m_M_AttributeSetInstanceName = null;
		m_M_Locator_ID = 0;
		int row = m_table.getSelectedRow();
		boolean enabled = row != -1;
		if (enabled) {
			Integer ID = m_table.getSelectedRowKey();
			if (ID != null) {
				m_M_AttributeSetInstance_ID = ID.intValue();
				m_M_AttributeSetInstanceName = (String) m_table.getValueAt(row, 1);
				//
				Object oo = m_table.getValueAt(row, 5);
				if (oo instanceof KeyNamePair) {
					KeyNamePair pp = (KeyNamePair) oo;
					m_M_Locator_ID = pp.getKey();
				}
			}
		}
		confirmPanel.getButton("Ok").setEnabled(enabled);
		if (log.isLoggable(Level.FINE))
			log.fine("M_AttributeSetInstance_ID=" + m_M_AttributeSetInstance_ID + " - " + m_M_AttributeSetInstanceName
					+ "; M_Locator_ID=" + m_M_Locator_ID);
	} // enableButtons

	// TODO: double click support for WListbox
	/**
	 * Mouse Clicked
	 * 
	 * @param e event
	 */
	/*
	 * public void mouseClicked(MouseEvent e) { // Double click with selected row =>
	 * exit if (e.getClickCount() > 1 && m_table.getSelectedRow() != -1) {
	 * enableButtons(); dispose(); } }
	 */
	// mouseClicked

	/**
	 * Get Attribute Set Instance
	 * 
	 * @return M_AttributeSetInstance_ID or -1
	 */
	public int getM_AttributeSetInstance_ID() {
		return m_M_AttributeSetInstance_ID;
	} // getM_AttributeSetInstance_ID

	/**
	 * Get Instance Name
	 * 
	 * @return Instance Name
	 */
	public String getM_AttributeSetInstanceName() {
		return m_M_AttributeSetInstanceName;
	} // getM_AttributeSetInstanceName

	/**
	 * Get Locator
	 * 
	 * @return M_Locator_ID or 0
	 */
	public int getM_Locator_ID() {
		return m_M_Locator_ID;
	} // getM_Locator_ID

	@Override
	public void tableChanged(WTableModelEvent event) {
		int row = event.getFirstRow();
		int col = event.getColumn();

		System.out.println(" row " + row + " col " + col);
		System.out.println(" row " + row + " col " + col);

	}

	private Vector<Vector<Object>> getPaymentData2(int rfq_ID) {

		Vector<Vector<Object>> data = new Vector<Vector<Object>>();
		ArrayList filterData = new ArrayList();

		int sl = 1;
		StringBuilder sql = new StringBuilder(
				"select cb2.name usrname , cb.name bp , mp.name,  to_char(DateTrx,'YYYY-MM-DD') \n"
						+ "from t_winnerhistory tw \n" + "join c_bpartner cb on(cb.c_bpartner_id = tw.c_bpartner_id)\n"
						+ "join m_product mp on(mp.m_product_id = tw.m_product_id)\n"
						+ "join ad_user au on(au.ad_user_id =tw.ad_user_id)\n"
						+ "join c_bpartner cb2 on(cb2.c_bpartner_id = au.c_bpartner_id)" + " where tw.C_RfQ_ID =  "
						+ rfq_ID + " order by usrname, cb.name ");

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			sl = 1;
			int sl1 = 1;

			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getString(1)); // 0
				line.add(rs.getString(2)); // 0
				line.add(rs.getString(3)); // 0
				line.add(rs.getString(4)); // 0

				filterData.add(line);

				sl = sl + 1;
			}
		} catch (SQLException e) {
			System.out.println(e.getMessage());
		} finally {
			DB.close(rs, pstmt);
		}

		data.clear();
		// ==================filter data
		for (int i = 0; i < filterData.size(); i++) {
			Vector line = (Vector) filterData.get(i);
			data.add(line);
		}

		// end

		return data;
	}

	public Vector<String> getPaymentColumnNames2() {
		// Header Info
		Vector<String> columnNames = new Vector<String>();
		columnNames.add("User                   ");
		columnNames.add("Supplier                                   ");
		columnNames.add("Product                                 ");
		columnNames.add("Date                                      ");

		return columnNames;
	}

	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();

		for (int i = 0; i < payList.size(); i++) {
			Vector line = (Vector) payList.get(i);
			WNumberEditor npf = (WNumberEditor) line.get(10);
			BigDecimal np = Env.ZERO;
			if (npf.getValue() != null)
				np = (BigDecimal) npf.getValue();

			String qq = "" + line.get(8);
			BigDecimal qty = new BigDecimal(qq);

			BigDecimal totalAmt = qty.multiply(np);
			WNumberEditor tvf = (WNumberEditor) line.get(12);
			tvf.setValue("" + totalAmt);
		}
	}

} // PAttributeInstance