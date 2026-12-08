package com.credence.ui.panels;

import com.credence.models.Account;
import com.credence.services.AccountService;
import com.credence.ui.Theme;
import com.credence.ui.components.DataTable;
import com.credence.ui.components.ResultBanner;
import com.credence.ui.components.SectionCard;
import com.credence.ui.components.StyledButton;
import com.credence.ui.components.StyledTextField;
import com.credence.ui.components.UiKit;
import com.credence.utils.Validator;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

// Screens 3, 4 and 5: open an account, close an account, view all accounts.
// All rules live in AccountService; this panel only validates the typed text
// and shows the result.
public class AccountsPanel extends JPanel implements Refreshable {
    private final AccountService accounts;
    private final StyledTextField nameField = new StyledTextField("Holder name");
    private final StyledTextField closeField = new StyledTextField("Account number");
    private final StyledButton openButton = new StyledButton("Open account", StyledButton.Kind.PRIMARY);
    private final StyledButton closeButton = new StyledButton("Close account", StyledButton.Kind.DANGER);
    private final ResultBanner banner = new ResultBanner("Results of your actions will appear here.");
    private final DataTable table = new DataTable("No accounts yet. Open the first one above.",
            "Account No", "Holder name", "Balance").alignRight(2);
    private final JLabel countLabel = new JLabel();

    public AccountsPanel(AccountService accounts) {
        this.accounts = accounts;
        setOpaque(false);
        setLayout(new BorderLayout(0, 18));

        nameField.setName("openName");
        closeField.setName("closeNo");
        openButton.setName("openBtn");
        closeButton.setName("closeBtn");

        JPanel forms = new JPanel(new GridLayout(1, 2, 20, 0));
        forms.setOpaque(false);
        forms.add(buildForm("Open account", "A number is assigned automatically and the balance starts at 0.",
                "Holder name", nameField, openButton));
        forms.add(buildForm("Close account", "Allowed only for a zero balance, with nothing waiting or undoable.",
                "Account number", closeField, closeButton));

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(forms, BorderLayout.NORTH);
        top.add(banner, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        SectionCard list = new SectionCard("All accounts", null);
        countLabel.setFont(Theme.sans(Font.BOLD, 12.5f));
        countLabel.setForeground(Theme.GOLD_DARK);
        list.header().add(countLabel, BorderLayout.EAST);
        list.body().add(table, BorderLayout.CENTER);
        add(list, BorderLayout.CENTER);

        openButton.addActionListener(e -> onOpen());
        nameField.addActionListener(e -> onOpen());
        closeButton.addActionListener(e -> onClose());
        closeField.addActionListener(e -> onClose());
        refresh();
    }

    private JPanel buildForm(String title, String subtitle, String label,
                             StyledTextField field, StyledButton button) {
        SectionCard card = new SectionCard(title, subtitle);
        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        JLabel l = UiKit.fieldLabel(label);
        l.setAlignmentX(0f);
        field.setAlignmentX(0f);
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setAlignmentX(0f);
        row.add(button, BorderLayout.WEST);
        col.add(l);
        col.add(javax.swing.Box.createVerticalStrut(6));
        col.add(field);
        col.add(javax.swing.Box.createVerticalStrut(14));
        col.add(row);
        card.body().add(col, BorderLayout.NORTH);
        return card;
    }

    private void onOpen() {
        String name = nameField.getText().trim();
        if (!Validator.isValidName(name)) {
            banner.show(ResultBanner.Kind.ERROR, "Invalid name",
                    "Use letters only (2 to 30 characters).");
            nameField.requestFocusInWindow();
            return;
        }
        Account a = accounts.openAccount(name);
        banner.show(ResultBanner.Kind.SUCCESS, "Account opened successfully",
                "Account number: " + a.getAccountNo(),
                "Holder name: " + a.getHolderName());
        nameField.setText("");
        refresh();
        nameField.requestFocusInWindow();
    }

    private void onClose() {
        long no = Validator.parseWholeNumber(closeField.getText().trim());
        if (no < 0 || no > 999_999_999L) {
            banner.show(ResultBanner.Kind.ERROR, "Invalid account number",
                    "Enter digits only, for example 5001.");
            closeField.requestFocusInWindow();
            return;
        }
        int accountNo = (int) no;
        AccountService.CloseResult r = accounts.closeAccount(accountNo);
        switch (r) {
            case SUCCESS -> {
                banner.show(ResultBanner.Kind.SUCCESS, "Account closed successfully",
                        "Account " + accountNo + " has been removed.");
                closeField.setText("");
            }
            case NOT_FOUND -> banner.show(ResultBanner.Kind.ERROR, "Account not found",
                    "There is no account with number " + accountNo + ".");
            case BALANCE_NOT_ZERO -> banner.show(ResultBanner.Kind.ERROR, "Balance is not zero",
                    "Account " + accountNo + " cannot be closed until its balance is 0.");
            case CUSTOMER_IN_LINE -> banner.show(ResultBanner.Kind.ERROR, "Customer is waiting in the line",
                    "Serve the customer first, then close account " + accountNo + ".");
            case HAS_UNDOABLE_TRANSACTION -> banner.show(ResultBanner.Kind.ERROR,
                    "Account has a transaction that can be undone",
                    "Account " + accountNo + " still has a transaction in the undo history.");
        }
        refresh();
        closeField.requestFocusInWindow();
    }

    @Override
    public void refresh() {
        Account[] all = accounts.getAllAccounts();
        Object[][] rows = new Object[all.length][];
        for (int i = 0; i < all.length; i++) {
            rows[i] = new Object[] { all[i].getAccountNo(), all[i].getHolderName(),
                    UiKit.money(all[i].getBalance()) };
        }
        table.setRows(rows);
        countLabel.setText(all.length + (all.length == 1 ? " account" : " accounts"));
    }
}
