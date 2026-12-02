/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package foodrescue;

import foodbank.exceptions.FoodBankException;
import foodbank.manager.InventoryManager;
import foodbank.models.StockItem;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import javax.swing.JOptionPane;

/**
 *
 * @author Scott McKeon
 */
public class FoodRescueGUI extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FoodRescueGUI.class.getName());

    private static final String SEARCH_PLACEHOLDER = "Enter search";
    private static final String DELETE_PLACEHOLDER = "Enter item ID";
    private static final String TYPE_PREPARED = "Prepared Meal";
    private static final String TYPE_PACKAGED = "Packaged Food";

    private RescueManager manager = new RescueManager();

    public FoodRescueGUI() {
        initComponents();
        try {
            manager.loadFromFile();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not load the saved data.");
        }
        setupLogic();
    }

    //runs when the form is opened in which it adds our first provider
    private void setupLogic() {
        //adds the first provider so the box isn't empty and shows how it looks
        if (manager.getProviders().isEmpty()) {
            manager.addProvider(new FoodProvider(manager.nextProviderId(), "Tesco", "Supermarket", "Dublin", "0851234567"));
        }
        fillProviderCombo();

        if (!manager.getFoodItems().isEmpty()) {
            outputTA.setText(manager.displayAllItems());
        }
        pack();
        setLocationRelativeTo(null);
    }

    //opens the provider form and hides this one
    private void openProviderForm() {
        AddProviderGUI form = new AddProviderGUI(manager, this);
        form.setVisible(true);
        setVisible(false); //hides the food screen
    }

    //fills the provider drop down menu with ones from the list
    public void fillProviderCombo() {
        providerCB.removeAllItems(); //this empties the drop down menu
        for (FoodProvider p : manager.getProviders()) {
            providerCB.addItem(p.getProviderName());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Check your input", JOptionPane.WARNING_MESSAGE);
    }

    private void save() {
        try {
            manager.saveToFile();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save your changes.");
        }
    }

    //this checks the form, makes the type of food picked and adds it to the list
    private void addFood() {
        String id = idTF.getText().trim();
        String name = nameTF.getText().trim();
        String quantityText = quantityTF.getText().trim();
        String expiry = expiryTF.getText().trim();
        String extra = extraTF.getText().trim();

        if (id.isEmpty() || name.isEmpty() || quantityText.isEmpty() || expiry.isEmpty() || extra.isEmpty()) {
            showError("Please fill in all required fields."); //makes sure none of the fields are empty
            return;
        }
        if (manager.findItemById(id) != null) {
            showError("That Item ID is already in use."); //checks if the id is already inputted so you can't have 2 of the same one
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityText);
        } catch (NumberFormatException ex) {
            quantity = 0;
        }
        if (quantity <= 0) {
            showError("Please enter a valid quantity.");  //checks to make sure the quantity isn't 0 as that makes no sense
            return;
        }

        if (!isValidDate(expiry)) {
            showError("Please enter a valid date.");  //checks the date is correct so you can't put in random numbers
            return;
        }

        //makes the type of food the user picked
        String type = (String) typeCB.getSelectedItem();
        FoodItem item;
        if (type.equals(TYPE_PREPARED)) {
            item = new PreparedMeal(id, name, quantity, expiry, extra);
        } else if (type.equals(TYPE_PACKAGED)) {
            item = new PackagedFood(id, name, quantity, expiry, extra);
        } else {
            item = new FreshFood(id, name, quantity, expiry, extra);
        }

        item.setProvider(manager.getProviders().get(providerCB.getSelectedIndex()));
        item.setUrgent(urgencyCheck.isSelected());
        manager.addFoodItem(item);
        save();

        //clears the form and shows the updated list
        idTF.setText("");
        nameTF.setText("");
        quantityTF.setText("");
        expiryTF.setText("");
        extraTF.setText("N/A");
        urgencyCheck.setSelected(false);
        outputTA.setText(manager.displayAllItems());
        outputTA.setCaretPosition(0);
        JOptionPane.showMessageDialog(this, name + " was added.");
    }

    //checks the date is day/month/year and the numbers are within a certain range
    private boolean isValidDate(String date) {
        String[] parts = date.split("/");
        if (parts.length != 3) {
            return false;
        }
        try {
            int day = Integer.parseInt(parts[0].trim());
            int month = Integer.parseInt(parts[1].trim());
            int year = Integer.parseInt(parts[2].trim());
            return day >= 1 && day <= 31 && month >= 1 && month <= 12 && year >= 2020 && year <= 2100;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    //shows every item with the search text in its name
    private void searchFood() {
        String text = searchTF.getText().trim();
        if (text.isEmpty() || text.equals(SEARCH_PLACEHOLDER)) {
            showError("Please enter a food name to search for.");
            return;
        }
        ArrayList<FoodItem> matches = manager.searchItems(text);
        if (matches.isEmpty()) {
            outputTA.setText("No items found.");
        } else {
            outputTA.setText(manager.formatItems(matches));
        }
        outputTA.setCaretPosition(0);
    }

    //deletes the item with the ID typed in the delete box, after asking to confirm
    private void deleteFood() {
        String id = deleteTF.getText().trim();
        if (id.isEmpty() || id.equals(DELETE_PLACEHOLDER)) {
            showError("Please enter an Item ID to delete.");
            return;
        }
        FoodItem item = manager.findItemById(id);
        if (item == null) {
            showError("Item not found.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete " + item.getName() + "?",
                "Please confirm", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            manager.deleteItem(id);
            save();
            deleteTF.setText(DELETE_PLACEHOLDER);
            outputTA.setText(manager.displayAllItems());
            outputTA.setCaretPosition(0);
        }
    }

    private void displayFood() {
        outputTA.setText(manager.displayAllItems());
        outputTA.setCaretPosition(0);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        finishBTN = new javax.swing.JButton();
        urgencyCheck = new javax.swing.JCheckBox();
        idTF = new javax.swing.JTextField();
        idLBL = new javax.swing.JLabel();
        nameLBL = new javax.swing.JLabel();
        nameTF = new javax.swing.JTextField();
        quantityLBL = new javax.swing.JLabel();
        quantityTF = new javax.swing.JTextField();
        expiryLBL = new javax.swing.JLabel();
        expiryTF = new javax.swing.JTextField();
        typeCB = new javax.swing.JComboBox<>();
        backBTN = new javax.swing.JButton();
        providerBTN = new javax.swing.JButton();
        providerCB = new javax.swing.JComboBox<>();
        searchTF = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        outputTA = new javax.swing.JTextArea();
        typeLBL = new javax.swing.JLabel();
        providerLBL = new javax.swing.JLabel();
        header1LBL = new javax.swing.JLabel();
        addBTN = new javax.swing.JButton();
        searchBTN = new javax.swing.JButton();
        deleteBTN = new javax.swing.JButton();
        deleteTF = new javax.swing.JTextField();
        displayBTN = new javax.swing.JButton();
        foodsLBL = new javax.swing.JLabel();
        extraLBL = new javax.swing.JLabel();
        extraTF = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Food Rescue");

        finishBTN.setText("Finish");
        finishBTN.addActionListener(this::finishBTNActionPerformed);

        urgencyCheck.setText("Mark as urgent (expiring soon)");

        idLBL.setText("Item ID:");

        nameLBL.setText("Food Name:");

        quantityLBL.setText("Quantity:");

        expiryLBL.setText("Expiry (dd/mm/yyyy):");

        typeCB.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Prepared Meal", "Packaged Food", "Fresh Food" }));

        backBTN.setText("Back");
        backBTN.addActionListener(this::backBTNActionPerformed);

        providerBTN.setText("Add Provider");
        providerBTN.addActionListener(this::providerBTNActionPerformed);

        providerCB.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tesco", "Lidl", "SuperValu", "Dunnes", "Aldi", "M&S", "Other" }));

        searchTF.setText("Enter search");
        searchTF.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                searchTFFocusGained(evt);
            }
        });

        outputTA.setColumns(28);
        outputTA.setEditable(false);
        outputTA.setLineWrap(true);
        outputTA.setRows(13);
        outputTA.setWrapStyleWord(true);
        jScrollPane1.setViewportView(outputTA);

        typeLBL.setText("Type:");

        providerLBL.setText("Provider:");

        header1LBL.setBackground(new java.awt.Color(46, 125, 50));
        header1LBL.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        header1LBL.setText("Food Rescue - Enter product information below");
        header1LBL.setAlignmentY(0.0F);
        header1LBL.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        header1LBL.setOpaque(true);

        addBTN.setText("Add");
        addBTN.addActionListener(this::addBTNActionPerformed);

        searchBTN.setText("Search");
        searchBTN.addActionListener(this::searchBTNActionPerformed);

        deleteBTN.setText("Delete");
        deleteBTN.addActionListener(this::deleteBTNActionPerformed);

        deleteTF.setText("Enter item ID");
        deleteTF.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                deleteTFFocusGained(evt);
            }
        });

        displayBTN.setText("Display");
        displayBTN.addActionListener(this::displayBTNActionPerformed);

        foodsLBL.setText("Your added foods:");

        extraLBL.setText("Extra information (Allergens, brand, food group):");

        extraTF.setText("N/A");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(222, 222, 222)
                        .addComponent(backBTN)
                        .addGap(31, 31, 31)
                        .addComponent(finishBTN)
                        .addGap(31, 31, 31)
                        .addComponent(providerBTN))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(quantityLBL)
                                            .addComponent(nameLBL)
                                            .addComponent(idLBL)
                                            .addComponent(expiryLBL)
                                            .addComponent(typeLBL)
                                            .addComponent(providerLBL))
                                        .addGap(25, 25, 25)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(providerCB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(typeCB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                                .addComponent(idTF)
                                                .addComponent(nameTF)
                                                .addComponent(quantityTF)
                                                .addComponent(expiryTF, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE))))
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(extraLBL)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(extraTF, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(deleteTF, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(deleteBTN)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(displayBTN))
                                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(searchTF, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(searchBTN))
                                    .addComponent(foodsLBL)))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(addBTN)
                                    .addComponent(urgencyCheck))
                                .addGap(0, 0, Short.MAX_VALUE)))))
                .addGap(70, 70, 70))
            .addComponent(header1LBL, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(header1LBL, javax.swing.GroupLayout.DEFAULT_SIZE, 65, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(foodsLBL)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(searchTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(searchBTN))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(deleteTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(deleteBTN)
                            .addComponent(displayBTN))
                        .addGap(102, 102, 102))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(idTF, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(idLBL, javax.swing.GroupLayout.Alignment.TRAILING))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(nameLBL)
                            .addComponent(nameTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(quantityTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(quantityLBL))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(expiryLBL)
                            .addComponent(expiryTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(typeCB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(typeLBL))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(providerCB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(providerLBL))
                        .addGap(15, 15, 15)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(extraTF, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(extraLBL))
                        .addGap(8, 8, 8)
                        .addComponent(urgencyCheck)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(addBTN)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(finishBTN)
                    .addComponent(backBTN)
                    .addComponent(providerBTN))
                .addGap(32, 32, 32))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void finishBTNActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_finishBTNActionPerformed
        if (manager.getFoodItems().isEmpty()) {
            dispose();
            return;
        }

        InventoryManager bank = InventoryManager.getInstance();
        StringBuilder report = new StringBuilder();
        int sent = 0;

        Iterator<FoodItem> it = manager.getFoodItems().iterator();
        while (it.hasNext()) {
            FoodItem f = it.next();
            try {
                StockItem item = bank.addRescueFood(f);
                report.append("OK     ").append(f.getName())
                        .append(" -> ").append(item.getStockId())
                        .append(" (").append(item.getStorageType()).append(")\n");
                it.remove();
                sent++;
            } catch (FoodBankException e) {
                report.append("FAILED ").append(f.getName())
                        .append(": ").append(e.getMessage()).append("\n");
            }
        }
        
        bank.saveToFile();
        save();
        
        JOptionPane.showMessageDialog(this, sent + " item(s) sent to the Food Bank.\n\n" + report);
        dispose();
    }//GEN-LAST:event_finishBTNActionPerformed

    private void backBTNActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backBTNActionPerformed
        dispose();
    }//GEN-LAST:event_backBTNActionPerformed

    private void addBTNActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addBTNActionPerformed
        addFood();
    }//GEN-LAST:event_addBTNActionPerformed

    private void searchBTNActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchBTNActionPerformed
        searchFood();
    }//GEN-LAST:event_searchBTNActionPerformed

    private void deleteBTNActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_deleteBTNActionPerformed
        deleteFood();
    }//GEN-LAST:event_deleteBTNActionPerformed

    private void displayBTNActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_displayBTNActionPerformed
        displayFood();
    }//GEN-LAST:event_displayBTNActionPerformed

    //clears the text in the search box when it's clicked
    private void searchTFFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_searchTFFocusGained
        if (searchTF.getText().equals(SEARCH_PLACEHOLDER)) {
            searchTF.setText("");
        }
    }//GEN-LAST:event_searchTFFocusGained

    //clears the text in the delete box when it's clicked
    private void deleteTFFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_deleteTFFocusGained
        if (deleteTF.getText().equals(DELETE_PLACEHOLDER)) {
            deleteTF.setText("");
        }
    }//GEN-LAST:event_deleteTFFocusGained

    private void providerBTNActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_providerBTNActionPerformed
        openProviderForm();
    }//GEN-LAST:event_providerBTNActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        try {
            javax.swing.UIManager.setLookAndFeel(javax.swing.UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FoodRescueGUI().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton addBTN;
    private javax.swing.JButton backBTN;
    private javax.swing.JButton deleteBTN;
    private javax.swing.JTextField deleteTF;
    private javax.swing.JButton displayBTN;
    private javax.swing.JLabel expiryLBL;
    private javax.swing.JTextField expiryTF;
    private javax.swing.JLabel extraLBL;
    private javax.swing.JTextField extraTF;
    private javax.swing.JButton finishBTN;
    private javax.swing.JLabel foodsLBL;
    private javax.swing.JLabel header1LBL;
    private javax.swing.JLabel idLBL;
    private javax.swing.JTextField idTF;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel nameLBL;
    private javax.swing.JTextField nameTF;
    private javax.swing.JTextArea outputTA;
    private javax.swing.JButton providerBTN;
    private javax.swing.JComboBox<String> providerCB;
    private javax.swing.JLabel providerLBL;
    private javax.swing.JLabel quantityLBL;
    private javax.swing.JTextField quantityTF;
    private javax.swing.JButton searchBTN;
    private javax.swing.JTextField searchTF;
    private javax.swing.JComboBox<String> typeCB;
    private javax.swing.JLabel typeLBL;
    private javax.swing.JCheckBox urgencyCheck;
    // End of variables declaration//GEN-END:variables
}
