(() => {
  const $ = id => document.getElementById(id);
  const money = n => new Intl.NumberFormat("en-US",{style:"currency",currency:"USD"}).format(n);
  let balance = 1000, status = "Verified", activeTab = "deposit", transactions = [];
  const rules = {
    Verified: {deposit:true, withdraw:true, transfer:true, statement:true},
    Suspended:{deposit:false, withdraw:false, transfer:false, statement:true},
    Closed:{deposit:false, withdraw:false, transfer:false, statement:true},
    Unverified:{deposit:false, withdraw:false, transfer:false, statement:true}
  };
  function notify(message, kind="info"){ $("notification").textContent=message; $("notification").className="notification "+kind; }
  function render(){
    $("balance").textContent=money(balance);
    $("account-status").textContent=status;
    $("account-status").className="status "+status.toLowerCase();
    const r=rules[status];
    $("tab-deposit").disabled=!r.deposit; $("tab-withdraw").disabled=!r.withdraw; $("tab-transfer").disabled=!r.transfer;
    ["deposit","withdraw","transfer"].forEach(t=>$("tab-"+t).classList.toggle("active",activeTab===t));
    $("submit-transaction").disabled=!r[activeTab];
    $("submit-transaction").textContent=activeTab==="deposit"?"Deposit funds":activeTab==="withdraw"?"Withdraw funds":"Transfer funds";
    $("recipient-wrap").classList.toggle("hidden",activeTab!=="transfer");
    $("transaction-count").textContent=transactions.length;
    const list=$("history-list"); list.innerHTML="";
    if(!transactions.length){list.innerHTML='<div class="empty-state" id="empty-history">No transactions yet. Your activity will appear here.</div>';return;}
    transactions.slice().reverse().forEach(t=>{
      const row=document.createElement("div"); row.className="history-item";
      const left=document.createElement("div"), title=document.createElement("strong"), date=document.createElement("small"), amount=document.createElement("span");
      title.textContent=t.type; date.textContent=t.detail; left.append(title,date);
      amount.className=t.credit?"credit":"debit"; amount.textContent=(t.credit?"+":"-")+money(t.amount);
      row.append(left,amount); list.append(row);
    });
  }
  function chooseTab(tab){
    if(!rules[status][tab]){notify(`Your ${status.toLowerCase()} account is view-only. This action is unavailable.`,"error");return;}
    activeTab=tab; notify(""); render(); $("amount").value="";
  }
  ["deposit","withdraw","transfer"].forEach(t=>$("tab-"+t).addEventListener("click",()=>chooseTab(t)));
  $("transaction-form").addEventListener("submit",e=>{
    e.preventDefault();
    if(!rules[status][activeTab]){notify(`Transaction unavailable for ${status.toLowerCase()} accounts.`,"error");return;}
    const raw=$("amount").value, amount=Number(raw);
    if(raw.trim()==="" || !Number.isFinite(amount)){notify("Please enter a valid amount.","error");return;}
    if(amount<=0){notify("Amount must be greater than zero.","error");return;}
    if(Math.round(amount*100)!==amount*100){notify("Amount can have no more than two decimal places.","error");return;}
    if(activeTab==="withdraw" && amount>balance){notify("Insufficient funds. Available balance is "+money(balance)+".","error");return;}
    if(activeTab==="transfer"){
      const recipient=$("recipient").value.trim();
      if(!/^\d{6,20}$/.test(recipient)){notify("Enter a valid recipient account number (6–20 digits).","error");return;}
      if(recipient==="123456789"){notify("You cannot transfer funds to the same account.","error");return;}
      if(amount>balance){notify("Insufficient funds. Available balance is "+money(balance)+".","error");return;}
    }
    if(activeTab==="deposit") balance=Math.round((balance+amount)*100)/100;
    else balance=Math.round((balance-amount)*100)/100;
    transactions.push({type:activeTab[0].toUpperCase()+activeTab.slice(1),amount,credit:activeTab==="deposit",detail:new Date().toLocaleString()});
    notify(activeTab[0].toUpperCase()+activeTab.slice(1)+" successful.","success");
    $("amount").value=""; render();
  });
  $("view-statement").addEventListener("click",()=>notify(transactions.length?`${transactions.length} transaction(s) shown in Recent Activity.`:"No transactions are available yet.","info"));
  $("apply-state").addEventListener("click",()=>{
    status=$("state-select").value; activeTab="deposit"; render();
    notify(`Account state changed to ${status} for testing.`, "info");
  });
  $("reset-demo").addEventListener("click",()=>{
    balance=1000;status="Verified";activeTab="deposit";transactions=[];$("state-select").value="Verified";$("amount").value="";$("recipient").value="";render();notify("Demo account reset successfully.","success");
  });
  render();
  window.bankDemo = {getState:()=>({balance,status,transactions:transactions.length}),setState:s=>{status=s;activeTab="deposit";render();},reset:()=> $("reset-demo").click()};
})();