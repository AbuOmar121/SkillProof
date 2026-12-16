# SkillProof --- Agent-Ready Project Brief

> **Purpose of this document:** Give an AI/software-development agent a
> clear, structured understanding of the SkillProof project, its
> problem, stakeholders, goals, scope, expected workflows, constraints,
> deliverables, and unresolved decisions.
>
> **Source:** Organized from the project description supplied by the
> project owner. Where the source is ambiguous or internally
> inconsistent, this document marks the item as **TBD** rather than
> inventing a decision.

------------------------------------------------------------------------

## 1. Project at a Glance

  -----------------------------------------------------------------------
  Item                                Description
  ----------------------------------- -----------------------------------
  Project name                        SkillProof

  Product type                        Web-based micro-credential and
                                      skill-evidence exchange platform

  Primary domain                      Education, digital credentials,
                                      skills verification

  Main users                          Credential Issuers, Learners,
                                      External Verifiers

  Core purpose                        Let approved organizations issue
                                      credentials, let learners manage
                                      and selectively share them, and let
                                      verifiers check their status

  Proposed frontend                   React.js, HTML, CSS

  Proposed backend                    Java with Spring Boot

  Proposed database                   MySQL

  Analysis/design methods             Structured Analysis and
                                      Object-Oriented Analysis and Design
                                      (OOAD)

  Standards inspiration               W3C Verifiable Credentials 2.0

  Data for prototype                  Synthetic or explicitly authorized
                                      data only

  Development budget ceiling          30,000 JOD

  Estimated development budget        28,500 JOD

  Stated final deadline               Monday, 4 January 2027
  -----------------------------------------------------------------------

## 2. Problem Statement

Students gain valuable skills and competencies through activities beyond
formal degree programs, including:

-   Short courses and workshops.
-   University laboratories and practical activities.
-   Community projects and extracurricular activities.
-   Other approved learning experiences.

However, evidence of these achievements is fragmented across
departmental systems, email accounts, and physical certificates.
Students therefore struggle to build and present a complete record of
their skills.

External employers and other verifiers cannot easily establish whether a
submitted certificate or skill claim is authentic, current, or revoked.
Verification often depends on manual communication with university
departments, creating delays and administrative effort.

There is currently no single, trusted, learner-controlled platform that
connects approved credential issuers, students, and external verifiers.

### Core problem in one sentence

**Skill evidence is fragmented, difficult to verify, and not easily
shared by learners in a secure, consent-controlled way.**

## 3. Why the Problem Matters

  ------------------------------------------------------------------------
  Problem               Impact                 Priority weight from source
  --------------------- --------------------- ----------------------------
  Evidence is scattered Students cannot                                 10
  across systems,       easily compile or     
  email, and paper      present a complete    
  certificates          skills profile        

  Credential            Employers and                                    9
  verification is slow  university staff      
  and manual            spend time contacting 
                        departments and       
                        checking records      

  No centralized,       Students lack a                                  8
  consent-based         secure way to manage  
  portfolio exists      and share credentials 
                        with specific         
                        verifiers             
  ------------------------------------------------------------------------

### Affected parties

-   **Learners:** Have difficulty collecting, managing, and presenting
    evidence of their skills.
-   **Credential issuers:** Need a consistent way to define competencies
    and issue trustworthy credentials.
-   **External verifiers (for example, employers):** Need a quick way to
    check credential authenticity and status.
-   **University administration:** Faces avoidable manual work and
    limited transparency across credentialing activities.

## 4. Proposed Solution

Build **SkillProof**, a web-accessible platform that connects three
primary user roles:

1.  **Issuers** --- authorized university departments or organizations
    that manage competency definitions and issue credentials based on
    approved evidence.
2.  **Learners** --- students who receive credentials, maintain a
    digital portfolio, and control how credentials are shared.
3.  **Verifiers** --- external employers or other authorized parties who
    request access to, and verify, credentials shared by a learner.

The platform should support the full credential lifecycle:

**Define competency → assess/confirm evidence → issue credential → add
to learner portfolio → obtain learner consent → share with verifier →
verify status → expire or revoke when applicable.**

The prototype should demonstrate this lifecycle using synthetic or
explicitly authorized data. It is not intended to connect to live
university student records or production blockchain infrastructure.

## 5. Project Goals and Success Outcomes

### 5.1 Goals

1.  Consolidate fragmented skill evidence into a unified competency
    catalog and learner portfolio.
2.  Automate credential verification and return a clear status.
3.  Give learners control over credential sharing through explicit,
    purpose-specific consent.
4.  Provide role-specific dashboards for issuers, learners, and
    verifiers.
5.  Maintain an auditable history of credential lifecycle events.

### 5.2 Expected outcomes

-   Learners can present a portable collection of verified
    micro-credentials.
-   Verifiers can check a credential without relying on a lengthy manual
    process.
-   Issuers can manage competency definitions and credential issuance
    consistently.
-   Learners can decide which verifier receives access, and for what
    stated purpose.
-   The university can improve transparency, trust, and operational
    efficiency.

### 5.3 Suggested measurable acceptance outcomes

These are proposed acceptance criteria to refine during requirements
analysis; they are not measured commitments in the source document.

-   An authorized issuer can create and manage a competency definition.
-   An authorized issuer can issue a credential to a learner.
-   The issued credential appears in the correct learner's portfolio.
-   A learner can grant consent to a specific verifier for a stated
    purpose.
-   A verifier without the required consent cannot access protected
    portfolio details.
-   A verifier can check a shared credential and receive one of the
    defined statuses.
-   An expired credential is reported as `EXPIRED`.
-   A revoked credential is reported as `REVOKED`.
-   A credential that cannot be reliably matched or validated is
    reported as `UNVERIFIED`.
-   Issuance, expiry, revocation, and relevant sharing/verification
    events are recorded in an audit history.
-   Users can access only the functions and data permitted by their
    role.

## 6. Stakeholders and Roles

  -----------------------------------------------------------------------
  Role                    Main responsibility     Expected capabilities
  ----------------------- ----------------------- -----------------------
  Issuer                  Defines competencies    Manage competency
                          and issues credentials  catalog, define
                                                  evidence criteria,
                                                  issue credentials,
                                                  apply validity rules,
                                                  view relevant records

  Learner                 Owns and manages a      View credentials,
                          personal credential     manage portfolio, grant
                          portfolio               or withdraw sharing
                                                  consent, share
                                                  credentials for a
                                                  stated purpose

  Verifier                Checks credentials      Submit/perform
                          shared by learners      verification, see
                                                  permitted credential
                                                  details, receive
                                                  verification status

  University/platform     Oversees platform       **TBD:**
  administrator           operation and           administration, account
                          authorized access       management, issuer
                                                  approval, audit
                                                  oversight, and platform
                                                  configuration
  -----------------------------------------------------------------------

> The source names three main dashboards but does not fully define a
> separate platform-administrator role. Confirm whether this role is
> required and what permissions it has.

## 7. Functional Capability Map

### 7.1 Competency Catalog Management

-   Authorized issuers can create and maintain competency definitions.
-   A competency should describe the skill or learning outcome.
-   The catalog should support evidence criteria.
-   Competencies may include attainment levels.
-   Only authorized users should manage issuer-controlled catalog
    information.

**Open decisions:** competency fields, categories, levels, approval
process, and whether competencies can be archived or edited after
credentials have been issued.

### 7.2 Credential Issuance

-   An authorized issuer issues a credential to a learner.
-   Issuance must be based on verified learning evidence.
-   A credential should be associated with a competency.
-   Credentials should support attainment levels and validity rules.
-   Issuance must be recorded in the audit history.

**Open decisions:** required credential fields, evidence attachment
rules, issuer approval steps, unique credential identifier format, and
whether an issued credential can be corrected.

### 7.3 Learner Portfolio

-   Each learner has a centralized portfolio.
-   The portfolio displays credentials issued to that learner.
-   Learners can review credential details and statuses.
-   Learners control sharing with specific verifiers and stated
    purposes.
-   The portfolio should not expose protected information to an
    unapproved verifier.

**Open decisions:** whether learners can add self-reported evidence,
whether they can hide credentials from their own portfolio view, and
what information is visible by default.

### 7.4 Consent-Based Sharing

-   A learner selects the credential(s) to share.
-   The learner selects or identifies the verifier.
-   The learner specifies the purpose of sharing.
-   The learner explicitly grants consent before access is provided.
-   Consent should be recorded and enforceable by the backend.
-   The system should define how consent can be withdrawn and what
    happens to an existing verifier session or link.

**Open decisions:** consent expiry, revocation behavior, share-link
security, verifier identity requirements, and whether sharing is
credential-specific or portfolio-wide.

### 7.5 Credential Verification

-   A verifier initiates a check for a credential shared by a learner.
-   The system checks the credential's identity and lifecycle status.
-   The system returns a clear result.

Required statuses from the source:

  -----------------------------------------------------------------------
  Status                              Meaning
  ----------------------------------- -----------------------------------
  `VALID`                             Credential is recognized and
                                      currently valid

  `EXPIRED`                           Credential has passed its validity
                                      period

  `REVOKED`                           Credential has been revoked by an
                                      authorized issuer

  `UNVERIFIED`                        The system cannot establish that
                                      the credential is valid and
                                      authentic
  -----------------------------------------------------------------------

The verifier should receive only the information permitted by the
learner's consent and the platform's authorization rules.

**Open decisions:** whether verification requires login, whether a
public verification URL or QR code is needed, what information each
status response contains, and how unknown or malformed credential
identifiers are handled.

### 7.6 Credential Expiry and Revocation

-   Credentials may have validity rules.
-   Expired credentials must be identified during verification.
-   Authorized issuers must be able to revoke credentials.
-   Revocation must update subsequent verification results.
-   Expiry and revocation events must be retained in the audit history.

**Open decisions:** automatic versus scheduled expiry processing,
permitted revocation reasons, whether revocation can be reversed, and
whether learners are notified.

### 7.7 Dashboards

Provide separate interfaces for:

-   **Issuer dashboard:** competency management, issuance workflows, and
    relevant credential records.
-   **Learner dashboard:** portfolio, credential details, sharing
    permissions, and consent history.
-   **Verifier dashboard:** shared credentials and verification results.

Dashboard metrics and reports are not specified in the source and should
be defined during requirements analysis.

## 8. Main End-to-End Workflows

### Workflow A --- Define a Competency

1.  Issuer signs in.
2.  Issuer opens competency management.
3.  Issuer creates or updates a competency definition.
4.  Issuer enters its description, evidence criteria, and attainment
    levels.
5.  System validates the input and saves the competency.
6.  System records the relevant audit event.

### Workflow B --- Issue a Credential

1.  Issuer selects a learner.
2.  Issuer selects the relevant competency.
3.  Issuer reviews or records the evidence used to establish attainment.
4.  Issuer sets the attainment level and validity details.
5.  Issuer confirms issuance.
6.  System creates the credential and associates it with the learner.
7.  Credential appears in the learner's portfolio.
8.  System records the issuance event.

### Workflow C --- Share a Credential

1.  Learner signs in and opens the portfolio.
2.  Learner selects one or more credentials.
3.  Learner identifies the intended verifier.
4.  Learner states the purpose of sharing.
5.  System presents the sharing details for review.
6.  Learner explicitly grants consent.
7.  System records the consent and enables access according to the
    approved sharing mechanism.

### Workflow D --- Verify a Credential

1.  Verifier opens the verification workflow.
2.  Verifier identifies the credential or opens the learner-authorized
    share.
3.  System checks that the verifier has permission to access the shared
    information.
4.  System checks the credential record and its validity/revocation
    state.
5.  System returns `VALID`, `EXPIRED`, `REVOKED`, or `UNVERIFIED`.
6.  System records the verification event where appropriate.

### Workflow E --- Revoke a Credential

1.  Authorized issuer locates the credential.
2.  Issuer selects the revoke action and provides a reason if required.
3.  System confirms the issuer is authorized.
4.  System updates the credential status.
5.  System records the revocation event.
6.  Future verification attempts return `REVOKED`.

## 9. Core Data Concepts

The following is a conceptual entity list to guide analysis and ERD
development. It is **not** a finalized database schema.

  -----------------------------------------------------------------------
  Concept / entity        Purpose                 Likely relationships
  ----------------------- ----------------------- -----------------------
  User                    Account and             Has a role; may be
                          authentication identity linked to a learner,
                                                  issuer, or verifier
                                                  profile

  Role / Permission       Controls access to      Assigned to users
                          platform functions      

  Learner Profile         Represents the learner  Owns credentials and
                          and portfolio owner     sharing consents

  Issuer                  Represents an approved  Manages competencies
                          credential-issuing      and issues credentials
                          organization or         
                          department              

  Verifier                Represents an employer  Receives
                          or other                learner-authorized
                          credential-checking     access and performs
                          party                   verification

  Competency              Defines a skill or      Has evidence criteria
                          learning outcome        and may be referenced
                                                  by credentials

  Evidence                Supports a learner's    Used in an issuance
                          attainment of a         decision
                          competency              

  Credential              Records an awarded      Belongs to a learner,
                          micro-credential        references a competency
                                                  and issuer, has a
                                                  lifecycle status

  Attainment Level        Describes the level     Associated with a
                          achieved                competency and/or
                                                  credential

  Consent / Share Grant   Records learner         Links learner,
                          permission for a        verifier, and shared
                          verifier and purpose    credential(s)

  Verification Request /  Records a verifier's    References credential
  Result                  check and returned      and verifier
                          status                  

  Audit Event             Records important       References actor and
                          lifecycle and access    affected record
                          events                  
  -----------------------------------------------------------------------

**Important:** Determine the exact entity boundaries, cardinalities,
mandatory fields, and deletion/retention rules during database analysis.
Do not treat this conceptual list as a final ERD.

## 10. Non-Functional Requirements

### 10.1 Security and Privacy

-   Enforce role-based access control.
-   Require explicit learner consent before sharing protected portfolio
    data.
-   Restrict verifier access to the approved credentials and purpose.
-   Protect authentication credentials and sensitive data.
-   Validate and authorize all backend requests; do not rely only on
    frontend visibility.
-   Use synthetic or explicitly authorized data for the prototype.

### 10.2 Auditability and Data Integrity

-   Maintain an immutable-style audit history for credential issuance,
    expiry, and revocation.
-   Record who performed an action and when it occurred.
-   Prevent unauthorized modification of credential lifecycle records.
-   Define how corrections are represented without silently erasing
    historical events.

> "Immutable-style" is a requirement for tamper-resistant history, not a
> mandate to use blockchain. The source explicitly excludes production
> blockchain infrastructure.

### 10.3 Usability and Accessibility

-   Provide clear, role-specific dashboards.
-   Make credential statuses easy to understand.
-   Support access from common internet-enabled devices.
-   Provide responsive web interfaces.

### 10.4 Standards Alignment

-   Use the W3C Verifiable Credentials 2.0 model as design inspiration.
-   Do not claim full standards compliance unless the implementation is
    assessed against the relevant specification and requirements.

### 10.5 Performance and Availability

The source does not specify measurable performance or availability
targets.

**TBD:** response-time targets, expected concurrent users, hosting
availability, backup frequency, recovery objectives, and supported
browsers.

## 11. Scope Boundaries

### 11.1 In Scope

-   Web-based platform prototype.
-   Competency catalog and evidence criteria management.
-   Credential issuance based on verified evidence.
-   Learner-owned credential portfolio.
-   Consent-controlled sharing with specific verifiers and stated
    purposes.
-   Credential verification and status responses.
-   Credential validity and revocation workflows.
-   Issuer, learner, and verifier dashboards.
-   Role-based authorization.
-   Audit history for credential lifecycle events.
-   Requirements, analysis, design, database, and interface
    documentation.
-   Synthetic or explicitly authorized datasets.

### 11.2 Explicitly Out of Scope

-   Integration with real university student databases.
-   Integration with government identity platforms.
-   Production-level blockchain infrastructure or cryptography.
-   Use of unauthorized real student records.
-   Any functionality not required to demonstrate the defined core
    workflows, unless approved through scope change.

## 12. Proposed Technology Stack

  Layer                          Proposed technology
  ------------------------------ -------------------------------------------
  Frontend                       React.js, HTML, CSS
  Backend                        Java, Spring Boot
  Database                       MySQL
  Analysis and design            Structured Analysis, OOAD, UML, DFDs, ERD
  Credential model inspiration   W3C Verifiable Credentials 2.0

The source states that the team has the required skills to use this
stack. Framework versions, authentication approach, deployment platform,
and supporting libraries remain **TBD**.

## 13. Project Management and Required Deliverables

### 13.1 Required project deliverables

1.  Software Requirements Specification (SRS).
2.  Structured Analysis models, including Data Flow Diagrams (DFDs).
3.  Object-Oriented Analysis and Design models, including relevant UML
    diagrams.
4.  Database design and Entity-Relationship Diagram (ERD).
5.  GUI mockups for issuer, learner, and verifier dashboards.
6.  Functional prototype demonstrating the core credential issuance and
    verification lifecycle (listed as a bonus implementation in the
    source).

### 13.2 Management methods

-   Earned Value Management (EVM) for schedule and budget monitoring.
-   Fishbone Diagram for risk analysis.
-   Scope, schedule, and budget tracking.

### 13.3 Source timeline estimates

  Phase            Main activities                                Estimated duration
  ---------------- -------------------------------------------- --------------------
  Planning         Scope, objectives, WBS, risk management                    1 week
  Analysis         Requirements, process analysis, SRS                       2 weeks
  Design           Architecture, ERD, OOAD models, interfaces                2 weeks
  Implementation   Core issuance and verification features                   4 weeks
  Testing          System testing and quality assurance                      2 weeks
  Deployment       Deployment and final documentation                         1 week
  **Total**                                                             **12 weeks**

**Schedule warning:** The source also sets a final deadline of **4
January 2027**. This brief was prepared on 16 December 2026, leaving
fewer than three weeks until that deadline. The estimated 12-week plan
cannot fit into the remaining time if work is starting now. Confirm the
actual project start date, current completion status, and whether the
deadline is fixed. If the deadline is fixed, define a reduced,
prioritized submission plan.

## 14. Budget and Economic Assumptions

### 14.1 Development budget

  Expense category                                   Amount
  ---------------------------------------- ----------------
  Development team salaries                      18,000 JOD
  Equipment and installations                     6,500 JOD
  Training                                              N/A
  Facilities                                            N/A
  Travel and miscellaneous                        1,000 JOD
  Licenses (tools and IDEs)                       3,000 JOD
  **Total estimated development cost**       **28,500 JOD**
  **Maximum permitted development cost**     **30,000 JOD**
  **Remaining budget headroom**               **1,500 JOD**

### 14.2 Annual operational cost

  -----------------------------------------------------------------------
  Service                                                     Annual cost
  ------------------------------ ----------------------------------------
  Hosting, cloud infrastructure,                                7,000 JOD
  and operational maintenance    

  **Total**                                            **7,000 JOD/year**
  -----------------------------------------------------------------------

### 14.3 Five-year benefit/cost figures supplied

  --------------------------------------------------------------------------------
  Category           Year 0     Year 1     Year 2     Year 3     Year 4     Year 5
  -------------- ---------- ---------- ---------- ---------- ---------- ----------
  Value of                0     15,000     16,000     17,000     18,000     19,000
  benefits                                                              

  Development       -28,500          0          0          0          0          0
  cost                                                                  

  Annual expense          0     -7,000     -7,000     -7,000     -7,000     -7,000

  Net               -28,500      8,000      9,000     10,000     11,000     12,000
  benefit/cost                                                          
  --------------------------------------------------------------------------------

The source reports a 7% discount rate, five-year NPV of approximately
**11,915 JOD**, cumulative discounted cash flow turning positive during
Year 4, and a payback period of **3 years and 218 days**.

Reported ROI calculations:

-   Total five-year benefits: 85,000 JOD.
-   Development plus five years of operating costs: 63,500 JOD.
-   Lifetime ROI: `(85,000 - 63,500) / 63,500 = 33.85%`.
-   Reported annualized ROI: `33.85% / 5 = 6.77%`.

**Financial validation required:** Recalculate the NPV, payback period,
and ROI from the final agreed cash-flow assumptions before submission.
Clarify whether operational costs continue beyond Year 5, whether
benefits are cash savings or estimated economic value, and whether the
annual ROI calculation is the intended metric.

## 15. Legal and Data Constraints

-   The source identifies Jordan's Personal Data Protection Law No. 24
    of 2023 as a relevant legal framework.
-   The platform must use explicit consent for sharing learner portfolio
    data.
-   The prototype must use synthetic or explicitly authorized datasets.
-   Real student-record integration is prohibited by the stated project
    constraints.
-   Legal compliance claims should be reviewed against the actual data
    flows and applicable requirements; consent alone should not be
    treated as proof that every legal obligation is satisfied.

## 16. Risks and Mitigations

  -----------------------------------------------------------------------
  Risk                    Why it matters          Suggested mitigation
  ----------------------- ----------------------- -----------------------
  Scope exceeds available The project has several Prioritize a
  time                    roles and lifecycle     demonstrable end-to-end
                          workflows, while the    workflow; freeze
                          stated deadline is      nonessential features
                          close                   

  Ambiguous consent model Incorrect access could  Define consent states,
                          expose learner          scope, expiry,
                          information             withdrawal, and
                                                  authorization rules
                                                  before implementation

  Weak credential         Verifiers may receive   Define credential
  integrity               misleading results      identifiers, issuer
                                                  authorization,
                                                  lifecycle rules, and
                                                  audit events

  Unclear role            Users may access        Create a
  permissions             functions or data       role-permission matrix
                          outside their           and enforce it on the
                          responsibilities        backend

  Incomplete audit        Issuance and revocation Define required audit
  history                 may be difficult to     events and protect
                          trace                   audit records from
                                                  ordinary modification

  Unclear standards       "Inspired by W3C VC     State precisely which
  expectations            2.0" could be mistaken  concepts are adopted
                          for full compliance     and what is outside the
                                                  prototype

  Budget assumptions are  Estimated benefits and  Validate estimates and
  uncertain               costs may not reflect   document assumptions
                          actual operation        

  Dataset/privacy         Real or unauthorized    Use synthetic test
  constraints are         records would violate   fixtures and review all
  breached                project boundaries      imported data
  -----------------------------------------------------------------------

## 17. Decisions and Questions an Agent Must Not Guess

Before finalizing detailed requirements, architecture, or
implementation, resolve these points:

1.  **Administrator role:** Is there a platform administrator in
    addition to Issuer, Learner, and Verifier?
2.  **Issuer approval:** Who authorizes an issuer, and can one issuer
    have multiple staff accounts?
3.  **Learner identity:** How are learners represented in the prototype,
    given that real university identity integration is excluded?
4.  **Evidence:** Is evidence uploaded as a file, entered as metadata,
    or simulated? What evidence types are allowed?
5.  **Credential format:** What exact fields must a credential contain?
    Is a standards-inspired JSON representation required?
6.  **Attainment levels:** Are levels predefined globally or configured
    per competency?
7.  **Consent granularity:** Is consent granted per credential, per
    portfolio, or both?
8.  **Verifier identity:** Must verifiers register and sign in, or can
    they use a secure share link?
9.  **Consent withdrawal:** What happens to previously shared links and
    active verifier sessions after consent is withdrawn?
10. **Expiry:** Are credentials expired automatically based on an expiry
    date?
11. **Revocation:** Who can revoke a credential, what reasons are
    recorded, and can revocation be reversed?
12. **Unverified status:** Which cases produce `UNVERIFIED` (unknown ID,
    invalid signature, missing record, unauthorized issuer, or other
    cases)?
13. **Audit events:** Which actions must be logged beyond issuance,
    expiry, and revocation?
14. **Notifications:** Are learners or verifiers notified about
    issuance, sharing, expiry, or revocation?
15. **Reporting:** Are dashboard statistics, exports, or reports
    required?
16. **Deployment:** Where will the prototype be hosted, and is
    deployment part of the assessed submission?
17. **Schedule:** What is the actual project start date and current
    progress? Is 4 January 2027 an immovable deadline?
18. **Financial model:** Are the benefit estimates, annual costs, NPV,
    and ROI required project outputs or illustrative estimates?

## 18. Recommended MVP Priority

If time is limited, implement and demonstrate this minimum end-to-end
path first:

1.  Create the three primary user roles and enforce role-based access.
2.  Allow an authorized issuer to create a competency.
3.  Allow the issuer to issue a credential to a learner using synthetic
    evidence.
4.  Display the credential in the learner's portfolio.
5.  Allow the learner to share that credential with a specific verifier
    for a stated purpose after explicit consent.
6.  Allow the verifier to check the credential and receive the correct
    status.
7.  Allow the issuer to revoke the credential and show `REVOKED` on a
    subsequent check.
8.  Record issuance, consent, verification, and revocation events in the
    audit history.

Treat advanced analytics, extensive reporting, external integrations,
and production-grade standards implementation as out of scope unless the
project owner explicitly prioritizes them.

## 19. Instructions for the AI/Software Agent

Use this document as the source of project context.

-   Do not invent requirements where this brief marks an item as
    **TBD**.
-   Preserve the three primary roles: Issuer, Learner, and Verifier.
-   Keep learner consent and backend authorization central to every
    sharing and verification design.
-   Design credential lifecycle behavior explicitly: issuance, validity,
    expiry, and revocation.
-   Treat the audit history as a core integrity requirement.
-   Use only synthetic or explicitly authorized data in the prototype.
-   Do not add real university, government identity, or production
    blockchain integrations.
-   Use the proposed React.js + Spring Boot + MySQL stack unless the
    project owner approves a change.
-   Separate confirmed requirements, assumptions, and open questions in
    generated artifacts.
-   When producing SRS, UML, DFD, ERD, API contracts, database schemas,
    UI designs, or code, ensure they are consistent with this brief.
-   Flag conflicts or missing decisions instead of silently choosing
    behavior.
-   Prioritize a small, testable end-to-end prototype if the stated
    deadline is fixed.

------------------------------------------------------------------------

## 20. One-Paragraph Brief for Agent Prompts

SkillProof is a web-based micro-credential exchange platform connecting
authorized university credential issuers, learners, and external
verifiers. Its purpose is to solve the fragmentation of student skill
evidence and the slow, manual process of credential verification.
Issuers manage competencies and issue credentials based on evidence.
Learners maintain a centralized portfolio and explicitly consent to
sharing selected credentials with specific verifiers for stated
purposes. Verifiers check shared credentials and receive `VALID`,
`EXPIRED`, `REVOKED`, or `UNVERIFIED` results. The system requires
role-based access control, privacy safeguards, and an immutable-style
audit history. The proposed stack is React.js, Java Spring Boot, and
MySQL. The prototype must use synthetic or explicitly authorized data
and must not integrate with real university records, government identity
systems, or production blockchain infrastructure. Required project
outputs include an SRS, DFDs, UML models, ERD, role-specific GUI
mockups, and ideally a working prototype of the credential lifecycle.
The stated budget ceiling is 30,000 JOD, the estimated development cost
is 28,500 JOD, and the stated final deadline is 4 January 2027. Confirm
unresolved requirements and schedule feasibility rather than making
assumptions.
