#!/usr/bin/env bash
# Functional smoke test: this domain has no concurrency — the comparison is
# structural. We send the same logical cases to both apps and print the decision.
#
#   Rules: age >= 18, monthlyIncome >= 1000, loanAmount <= 10x income, creditScore >= 600
#
# Usage: ./smoke-test.sh
set -u

VIBE="http://localhost:8096/loans"                       # field: requestedAmount
ARCH="http://localhost:8097/api/loan-applications"       # field: loanAmount

post() {  # $1=url  $2=amountField  $3=json-body-without-amount-field  $4=amount
  curl -s -X POST "$1" -H 'Content-Type: application/json' \
    -d "${3%\}}, \"$2\": $4}" | head -c 400
  echo
}

cases() {  # $1=url $2=amountField
  echo "  approved (age 30, income 5000, amount 20000, score 720):"
  post "$1" "$2" '{"applicantName":"Ana","age":30,"monthlyIncome":5000,"creditScore":720' 20000
  echo "  rejected age (17):"
  post "$1" "$2" '{"applicantName":"Beto","age":17,"monthlyIncome":5000,"creditScore":720' 20000
  echo "  rejected income (800):"
  post "$1" "$2" '{"applicantName":"Cata","age":30,"monthlyIncome":800,"creditScore":720' 2000
  echo "  rejected amount (>10x income):"
  post "$1" "$2" '{"applicantName":"Dani","age":30,"monthlyIncome":2000,"creditScore":720' 50000
  echo "  rejected score (550):"
  post "$1" "$2" '{"applicantName":"Eze","age":30,"monthlyIncome":5000,"creditScore":550' 20000
}

echo "=== VIBECODER (con skills) — $VIBE ==="
cases "$VIBE" "requestedAmount"
echo
echo "=== ARCHITECT (conceptos DDD) — $ARCH ==="
cases "$ARCH" "loanAmount"
