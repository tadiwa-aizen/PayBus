Ka1 Zimbabwe Pre-Development Research & Product Blueprint
The completed report synthesizes the supplied mPOS investor proposal, 2026 Ka1 pilot proposal, and Paybus Ledger prototype, including the payment-flow diagram and the prototype’s offline ledger, inventory, cash-up, accounting and sync logic.

Deliverables
The report is available in both editable Word and PDF formats:

Download the full DOCX report

Download the full PDF report

Principal findings
The research confirms that the underlying opportunity is substantial: ZIMSTAT reports 204,798 operational establishments, of which 76.1% are informal and 87.9% are micro-enterprises. However, the project documents currently make several claims that should not yet be converted into product promises—for example, that informal merchants can universally onboard using only an ID and phone number, that Ka1 can obtain direct Zimswitch API access, that card transactions can simply be queued offline, or that ordinary app-generated reports would automatically constitute ZIMRA-compliant fiscal documents.

RBZ's current public requirements are particularly important for the development sequence. A non-bank payment provider is expected to work with a bank, submit its application through that bank, demonstrate governance, AML/CFT, consumer-protection, settlement, technology, risk and audit controls, and must not conduct a pilot test or live launch without the requisite regulatory approval. This means the Android application can be built now as a non-transacting prototype, but a real-money field pilot should be treated as a separate regulatory gate.

The report also corrects an important integration assumption in the proposal. Zimswitch currently states publicly that its general API is available to Zimswitch member banks, and tells merchants seeking POS services to approach their bank. The architecture therefore treats the sponsor bank/acquirer as the likely route to Zimswitch rather than assuming Ka1 can directly connect itself.

Zimbabwe's payment mix also argues for a broader product than a card reader alone. The current product strategy in the report is therefore built around a merchant system of record supporting cash, USD, ZiG, mobile-money, QR/bank and card tenders, rather than making card acceptance the sole value proposition. This closely follows the strongest part of the supplied Paybus prototype: an immutable merchant record where sales, stock, cash, journals, proof of turnover and reconciliation all derive from the same transaction history.

Regulatory and privacy conclusions
The report maps the National Payment Systems framework, sponsor-bank requirements, RBZ sandbox, AML/CFT, Consumer Protection Act, Cyber and Data Protection Act, POTRAZ rules, ZIMRA, fiscalisation/FDMS, NSSA and local-authority considerations. RBZ's March 2026 QR framework is also covered because interoperable QR may be a useful lower-hardware complement to SoftPOS; the guideline expressly places QR payment services within the existing payments, AML, data-protection, consumer-protection and interoperability framework.

For privacy, the report treats POTRAZ compliance as an architectural requirement rather than paperwork for later. It includes a data inventory, recommended treatment of national-ID/KYC information, payment data, location/device data, customer telephone numbers and biometrics, along with DPO, controller-licensing, breach-response and cross-border hosting considerations. Google Play's current privacy rules additionally require an accurate Data Safety declaration and impose special handling expectations for financial/payment information and government identifiers.

ZIMRA integration is deliberately separated into two concepts. Ordinary sales records, turnover reports and accounting exports can be useful management information, but ZIMRA's official guidance says fiscalisation operates through approved fiscal mechanisms and FDMS. Consequently, the report recommends that the prototype label its documents as non-fiscal until an actual FDMS route is agreed and tested.

Android architecture conclusion
The recommended prototype is a native Kotlin + Jetpack Compose Android application with Room/SQLite as the local source of truth, a durable outbox, WorkManager synchronization, server-side idempotency, immutable/reversing ledger events, Android Keystore-backed encryption and explicit reconciliation states. Google Play now requires new applications and updates submitted after 31 August 2026 to target Android 16 / API 36 or higher, so the report uses API 36 as the target baseline while leaving the minimum supported Android version subject to an actual Zimbabwe merchant-device survey.

The single most important architectural rule is that offline POS operation and offline card authorization are not the same thing. Ka1 can continue creating sales, moving stock, recording cash/mobile tenders and producing its ledger while disconnected. It should not store raw PANs, CVVs, track data or EMV authentication data to “sync the card later.” Live Tap-on-Phone should instead be supplied by an acquirer-backed, certified mobile-payment stack built around the applicable PCI MPoC/EMV requirements.

The report includes architecture and workflow diagrams, a proposed data model, sync/conflict-resolution rules, authentication and lost-device handling, payment state machines, role/permission matrix, screen map, functional and non-functional requirements, an offline edge-case test suite, security threat model, prioritized backlog and explicit acceptance criteria.

Recommended development sequence
The recommended path is to build the Ka1 Merchant OS prototype first: quick selling, inventory, USD/ZiG ledger, mixed tenders, blind cash-up, owner reporting, immutable accounting and reliable offline synchronization, using synthetic data and a fake payment-provider adapter. In parallel, the founders should obtain sponsor-bank/acquirer proposals, clarify Ka1's precise classification with RBZ, confirm the Zimswitch certification/integration route, settle POTRAZ requirements and conduct the proposed merchant/device/network field study.

Only after those gates are satisfied should live KYC, certified mPOS/SoftPOS, settlement, QR/mobile-money APIs and any ZIMRA FDMS integration be switched on. This avoids making the prototype dependent on regulatory or commercial capabilities that have not yet been granted, while preserving the part of the project that can already be built and tested safely.


a1 Android mPOS: Pre-Build Research Report (Zimbabwe)
This report covers regulation, data law, tax, connectivity and market data, and turns them into build requirements for the app. I did not open your second Word proposal or the Paybus prototype file, so it is based on the Ka1 PDF plus web research. The coverage of user research, competitors and technical standards is also thin (see Gaps below), so treat this as a first-pass brief and not the "all possible research" you asked for.

Fixes to your proposal first
Budget mismatch. The proposal says "Target Pilot Budget: USD $10,000", but the line items add up to $15,000 ($450 + $7,500 + $800 + $4,500 + $1,750). Investors will spot this.
Stale market figure. The USD 5.93bn is Q2 2025 retail volume, up 34% on Q1's $4.4bn, with about 152,000 POS terminals . RBZ has since published Q3 and Q4 2025 reports, so update the figure from those .
Sandbox timing. RBZ's approval requirements say no pilot tests or live launch may happen without regulatory approval . A "90-day pilot" therefore cannot start until the sandbox or licence is approved. A prototype with no real money or real customers is fine.
Data law is missing. The proposal lists payments and AML laws but not the Cyber and Data Protection Act, which applies directly to you (see below).
Check S.I. 17 of 2025. I could not verify the $5,000 application fee or the 2% of turnover licence fee, capped at $50k. Get the gazetted text before you quote it.
Regulation
RBZ Fintech Regulatory Sandbox

The sandbox covers activities RBZ can oversee under the Reserve Bank Act, Banking Act, NPS Act [Chap 24:23], Money Laundering and Proceeds of Crime Act [Chap 9:24] and Exchange Control Act. It has four phases: pre-application, application and evaluation, testing, and exit and deployment .
Applicants must show a need for live testing and an "unconditional intention to deploy" in Zimbabwe. They must also show genuine innovation backed by market research, and safeguards that include resources to compensate customers for losses .
Participants must follow confidentiality, KYC and AML/CFT rules at all times .
The checklist asks for company registration, directors' police clearance, a risk assessment, technical architecture, a comparison with existing market offers, third-party agreements, sandbox boundary conditions and a deployment plan. It also asks for quantified financial-inclusion estimates .
Payment provider approval

RBZ's retail payment provider requirements include a business plan with financials, a risk framework with transaction limits, and signed third-party contracts .
They also ask for clearing and settlement arrangements, and pricing, dispute and customer-protection policies .
The AML section covers a ML/TF risk assessment, beneficial ownership, PEPs, customer due diligence, record keeping and suspicious transaction reports. They also ask for a systems integrity and audit report that includes pilot test results .
RBZ also issued a QR code guideline in March 2026 . Read it, since QR payments will compete with card taps.
Data protection (Cyber and Data Protection Act [Chapter 12:07])
POTRAZ is the Data Protection Authority. Anyone who decides the purposes and means of processing, especially for commercial gain, must hold a data controller licence . Licences are tiered by number of data subjects and last twelve months .
SI 155 of 2024 introduced the licensing. POTRAZ says organisations processing data on 50 or more people generally need a licence, a certified Data Protection Officer, and prompt breach reporting .
POTRAZ announced mandatory compliance inspections from 1 September 2026 . Ka1 would already be inside that regime.
Consent or another lawful basis is required. Data must be collected for specific purposes and processed lawfully, fairly and transparently .
Sending data abroad requires an "adequate" destination, and a Data Protection Impact Assessment is expected . This is a secondary, unrated source, so verify it against the Act. If you host in the cloud (for example in the EU), this needs legal advice.
Tax
IMTT (intermediated money transfer tax) was reported in the November 2026 budget as moving from 1.5% to 1.25% on ZiG transfers and from 2% to 1.75% on foreign-currency transfers . That source is unrated, so confirm it against the Finance Act or ZIMRA.
Pre-budget complaints put the cumulative cost of electronic USD payments at about 4% . Your proposed 2.5–3% merchant fee sits on top of this, so test merchant willingness to pay and be clear about who bears IMTT.
Your ZIMRA "tax-ready export" feature is a good idea. Confirm the actual TaRMS formats with ZIMRA, because I did not research them.
Users and connectivity
Phones and coverage

96.4% of households have a mobile phone, and 75.1% own a smartphone. Smartphone ownership is 87.4% in urban areas and 65.9% in rural areas .
4G/LTE covers 95.9% of the urban population but only 29.0% of the rural population (POTRAZ Q4 2025, reported secondhand) .
Data costs

Many Zimbabweans spend more than 10% of monthly income to stay online .
5 GB of data costs roughly US$7–9 .
Payment habits

EcoCash has historically processed most mobile money activity, and USSD remains central to how people pay .
What this means for the app

Target low-to-mid-range Android phones and minimise data per transaction.
Offline-first is justified by the coverage gap, the cost of data and power cuts.
Merchants will expect mobile-money and QR options alongside cards. A card-only product may struggle, so research this directly.
Offline-first design
Offline card acceptance is a regulatory and fraud risk, not just an engineering task. These are my recommendations and are not drawn from the sources above.

Local storage. Store the queue in an encrypted local database on the phone, such as SQLCipher or Room with Android Keystore keys.
Sync. Each transaction needs a unique idempotency key, so retries never double-charge. Use a background sync worker with exponential backoff, via WorkManager.
Card data. Never store PANs, PINs or track data. Use tokenised or EMV-encrypted payloads only.
Offline limits. Set a per-transaction cap, a cumulative offline cap and a time limit. Decline over the limits. Real offline authorisation is limited, so many designs queue only non-card records, such as cash sales, and authorise card payments online.
Receipts. Print "pending" receipts and add a visible sync status in the UI.
Data use. Compress payloads, batch uploads and show the data cost per transaction.
Security. Use certificate pinning, root and emulator detection, and device binding.
Merchant reconciliation. Show clear ledger states: pending, authorised, settled, failed.
Compliance rules to build in
Android SoftPOS. SoftPOS must follow PCI MPoC (Mobile Payments on COTS), certified by Visa, Mastercard and Zimswitch. This is the biggest hidden cost and timeline risk in your plan. Your $7,500 app budget and "Ka1 Proprietary SoftPOS Engine" are unrealistic unless you license a certified SoftPOS SDK from an acquirer or vendor. I did not research this, so treat it as a priority question for your sponsor bank.
Merchant KYC. Your "10-minute onboarding" must still meet RBZ customer due diligence. Use tiered KYC with transaction and balance limits for low-documentation merchants, and collect national ID, a selfie and a phone number.
Dual currency. Display and settle USD and ZiG as separate ledgers. Record the exchange rate at transaction time, since RBZ reports convert USD to ZiG at the interbank rate .
AML. Add transaction monitoring rules, suspicious activity flagging, audit logs and five-plus-year record retention. Check the retention period in the Act.
Consumer protection. Include a dispute and refund flow and complaint handling .
Data protection. Include consent screens, a privacy notice, data minimisation and an in-app breach process.
Unanswered questions to resolve before coding
Which sponsor bank will you use, and does it already offer an acquiring or SoftPOS SDK?
Do you need a PSP licence, or does the sandbox cover you? Confirm with RBZ's National Payment Systems division before you promise investors a timeline.
How will you comply with PCI and scheme rules for SoftPOS?
What do merchants actually want? Interview 15–20 informal traders in Mbare, Avondale and Eastgate. My research does not cover this.
Which competitors are active, such as Zimswitch-linked bank POS, EcoCash merchant payments, OneMoney, Paynow and InnBucks? I did not research them.
Will you comply with the Exchange Control Act for any cross-border flows?
Gaps in this report
I did not cover the following:

Competitor analysis and pricing.
Direct user-research evidence.
Full text of S.I. 17 of 2025 and the NPS Act.
Zimswitch and Visa/Mastercard certification processes.
Hardware sourcing.
Cyber-crime and e-transactions law.
Do you want me to take on those gaps next? I'd start with the competitor landscape and SoftPOS certification, since they affect your build most.