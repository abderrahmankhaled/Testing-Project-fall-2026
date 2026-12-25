"""Selenium UI tests for Northstar Bank demo.
Run: pip install -r requirements.txt
     python run_app.py
     (in another terminal) python -m unittest discover -s tests -v
Chrome/ChromeDriver must be available. Set BANK_URL to override the app URL.
"""
import os
import unittest
from selenium import webdriver
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC

URL = os.getenv("BANK_URL", "http://127.0.0.1:8000")

class BankingUITests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        options = webdriver.ChromeOptions()
        options.add_argument("--headless=new")
        options.add_argument("--window-size=1440,1000")
        options.add_argument("--no-sandbox")
        cls.driver = webdriver.Chrome(options=options)
        cls.wait = WebDriverWait(cls.driver, 8)

    @classmethod
    def tearDownClass(cls):
        cls.driver.quit()

    def setUp(self):
        self.driver.get(URL)
        # The demo controls are inside a collapsed <details> element.
        self.driver.find_element(By.CSS_SELECTOR, "details.demo-tools summary").click()
        self.driver.find_element(By.ID, "reset-demo").click()

    def text(self, element_id):
        return self.driver.find_element(By.ID, element_id).text

    def set_state(self, state):
        select = self.driver.find_element(By.ID, "state-select")
        select.send_keys(state)
        self.driver.find_element(By.ID, "apply-state").click()

    def enter_amount(self, value):
        field = self.driver.find_element(By.ID, "amount")
        field.clear()
        if value is not None:
            field.send_keys(str(value))

    def submit(self):
        self.driver.find_element(By.ID, "submit-transaction").click()

    def test_dashboard_renders(self):
        self.assertTrue(self.driver.find_element(By.ID, "client-name").is_displayed())
        self.assertTrue(self.driver.find_element(By.ID, "account-number").is_displayed())
        self.assertEqual(self.text("balance"), "$1,000.00")

    def test_initial_status_is_verified(self):
        self.assertEqual(self.text("account-status"), "Verified")

    def test_transaction_controls_visible(self):
        for element_id in ["tab-deposit", "tab-withdraw", "tab-transfer", "view-statement"]:
            self.assertTrue(self.driver.find_element(By.ID, element_id).is_displayed())

    def test_valid_deposit_updates_balance(self):
        self.enter_amount("100")
        self.submit()
        self.assertEqual(self.text("balance"), "$1,100.00")
        self.assertIn("successful", self.text("notification").lower())

    def test_zero_deposit_rejected(self):
        self.enter_amount("0")
        self.submit()
        self.assertIn("greater than zero", self.text("notification").lower())
        self.assertEqual(self.text("balance"), "$1,000.00")

    def test_negative_deposit_rejected(self):
        self.enter_amount("-10")
        self.submit()
        self.assertIn("greater than zero", self.text("notification").lower())
        self.assertEqual(self.text("balance"), "$1,000.00")

    def test_empty_deposit_rejected(self):
        self.enter_amount(None)
        self.submit()
        self.assertIn("valid amount", self.text("notification").lower())

    def test_valid_withdrawal_updates_balance(self):
        self.driver.find_element(By.ID, "tab-withdraw").click()
        self.enter_amount("100")
        self.submit()
        self.assertEqual(self.text("balance"), "$900.00")

    def test_withdrawal_over_balance_rejected(self):
        self.driver.find_element(By.ID, "tab-withdraw").click()
        self.enter_amount("1001")
        self.submit()
        self.assertIn("insufficient funds", self.text("notification").lower())
        self.assertEqual(self.text("balance"), "$1,000.00")

    def test_withdrawal_equal_to_balance_allowed(self):
        self.driver.find_element(By.ID, "tab-withdraw").click()
        self.enter_amount("1000")
        self.submit()
        self.assertEqual(self.text("balance"), "$0.00")

    def test_two_decimal_places_allowed(self):
        self.enter_amount("10.25")
        self.submit()
        self.assertEqual(self.text("balance"), "$1,010.25")

    def test_more_than_two_decimal_places_rejected(self):
        self.enter_amount("10.257")
        self.submit()
        self.assertIn("two decimal", self.text("notification").lower())

    def test_suspended_account_is_view_only(self):
        self.set_state("Suspended")
        self.assertEqual(self.text("account-status"), "Suspended")
        self.assertTrue(self.driver.find_element(By.ID, "submit-transaction").get_attribute("disabled"))
        self.assertTrue(self.driver.find_element(By.ID, "view-statement").is_enabled())

    def test_closed_account_is_view_only(self):
        self.set_state("Closed")
        self.assertEqual(self.text("account-status"), "Closed")
        self.assertTrue(self.driver.find_element(By.ID, "submit-transaction").get_attribute("disabled"))

    def test_unverified_account_is_view_only(self):
        self.set_state("Unverified")
        self.assertEqual(self.text("account-status"), "Unverified")
        self.assertTrue(self.driver.find_element(By.ID, "submit-transaction").get_attribute("disabled"))

    def test_verified_account_allows_withdraw(self):
        self.assertTrue(self.driver.find_element(By.ID, "tab-withdraw").is_enabled())

    def test_verified_account_allows_transfer(self):
        self.assertTrue(self.driver.find_element(By.ID, "tab-transfer").is_enabled())

    def test_transfer_requires_recipient(self):
        self.driver.find_element(By.ID, "tab-transfer").click()
        self.enter_amount("10")
        self.submit()
        self.assertIn("recipient account", self.text("notification").lower())

    def test_transfer_rejects_same_account(self):
        self.driver.find_element(By.ID, "tab-transfer").click()
        self.driver.find_element(By.ID, "recipient").send_keys("123456789")
        self.enter_amount("10")
        self.submit()
        self.assertIn("same account", self.text("notification").lower())

    def test_transfer_validates_recipient_and_balance(self):
        self.driver.find_element(By.ID, "tab-transfer").click()
        self.driver.find_element(By.ID, "recipient").send_keys("987654321")
        self.enter_amount("10")
        self.submit()
        self.assertEqual(self.text("balance"), "$990.00")

    def test_statement_feedback(self):
        self.driver.find_element(By.ID, "view-statement").click()
        self.assertIn("no transactions", self.text("notification").lower())

    def test_successful_transaction_appears_in_history(self):
        self.enter_amount("25")
        self.submit()
        self.assertEqual(self.text("transaction-count"), "1")
        self.assertIn("Deposit", self.text("history-list"))

    def test_reset_restores_demo_account(self):
        self.enter_amount("50")
        self.submit()
        self.driver.find_element(By.ID, "reset-demo").click()
        self.assertEqual(self.text("balance"), "$1,000.00")
        self.assertEqual(self.text("account-status"), "Verified")
        self.assertEqual(self.text("transaction-count"), "0")

if __name__ == "__main__":
    unittest.main(verbosity=2)
