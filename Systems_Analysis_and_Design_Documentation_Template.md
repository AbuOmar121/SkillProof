# Systems Analysis and Design Project Documentation Template

**Academic Year:** Fall Semester 2026/2027

> **Instructions:** Replace all bracketed placeholders with
> project-specific information. Remove instructional notes before final
> submission. Keep section numbering consistent. Include diagrams,
> tables, screenshots, and supporting evidence where requested. If a
> section is not applicable, state why rather than silently omitting it.

------------------------------------------------------------------------

# Cover Page

**Project Title:** \[Enter project title\]

**Course:** Systems Analysis and Design

**Semester:** Fall Semester 2026/2027

**Student Names and IDs:**

    No. Student Name       Student ID
  ----- ------------------ ----------------
      1 \[Student name\]   \[Student ID\]
      2 \[Student name\]   \[Student ID\]
      3 \[Student name\]   \[Student ID\]
      4 \[Student name\]   \[Student ID\]

**Project Supervisor:** \[Supervisor name\]

**Department:** \[Department name\]

**Faculty:** \[Faculty name\]

**University:** \[University name\]

**Submission Date:** \[DD Month YYYY\]

------------------------------------------------------------------------

# Version Control and Document Revision History

Record each significant change made to this document.

  Version   Date       Author(s)     Description of Changes
  --------- ---------- ------------- ------------------------
  0.1       \[Date\]   \[Name(s)\]   Initial draft
  0.2       \[Date\]   \[Name(s)\]   \[Summary of changes\]
  1.0       \[Date\]   \[Name(s)\]   Final version

------------------------------------------------------------------------

# AI Use Declaration

Select and complete the statement that accurately reflects the team's
use of AI tools.

## If AI tools were used

The team used the following AI tools during the preparation and
development of this project:

  -----------------------------------------------------------------------
  AI Tool           Purpose of Use    Affected          Verification
                                      Deliverables      Performed
  ----------------- ----------------- ----------------- -----------------
  \[Tool name\]     \[How it was      \[Sections,       \[How the output
                    used\]            diagrams, code,   was checked\]
                                      etc.\]            

  \[Tool name\]     \[How it was      \[Sections,       \[How the output
                    used\]            diagrams, code,   was checked\]
                                      etc.\]            
  -----------------------------------------------------------------------

The team reviewed and verified AI-assisted content for accuracy,
consistency, relevance, and compliance with the project requirements.
The team remains fully responsible for the submitted work, including all
analysis, design decisions, diagrams, implementation, and documentation.

## If no AI tools were used

The team declares that no AI tools were used in preparing this project
or its deliverables.

------------------------------------------------------------------------

# Executive Summary

Provide a comprehensive overview of the project. Summarize its purpose,
the problem it addresses, objectives, proposed solution, methodology,
expected benefits, and potential risks. The summary should give
stakeholders a clear understanding of the project's value and importance
without requiring them to read the entire document.

------------------------------------------------------------------------

# Table of Contents

\[Generate the table of contents automatically in the document editor
after applying heading styles.\]

# List of Figures

\[List each figure number, title, and page number. Update automatically
where possible.\]

# List of Tables

\[List each table number, title, and page number. Update automatically
where possible.\]

# Naming Conventions and Definitions

Define the important terms, acronyms, abbreviations, and naming
conventions used throughout the document.

  Term / Acronym   Definition
  ---------------- -----------------------------------
  \[Term\]         \[Definition\]
  \[Acronym\]      \[Expanded form and explanation\]

------------------------------------------------------------------------

# 1.0 Project Initiation

## 1.1 Project Overview

Provide a brief introduction to the project, including its purpose, the
problem it addresses, its intended users, and its high-level scope.

## 1.2 Vision Document

Describe the project's long-term vision and the value it aims to
provide.

Include, where applicable:

-   **Problem Description:** Explain the current situation and why a
    solution is needed.
-   **System Capabilities:** Summarize the main capabilities the
    proposed system is expected to provide.
-   **Business Benefits:** Explain the expected value for users,
    organizations, and other stakeholders.

## 1.3 Problem Definition

Clearly describe the current problem and establish the issues,
objectives, requirements, and constraints that guide the proposed
solution.

### 1.3.1 Issues

Identify the main issues in the current situation. Explain their effects
and assign a priority or weight where appropriate.

    No. Issue       Impact / Explanation     Priority or Weight
  ----- ----------- ---------------------- --------------------
      1 \[Issue\]   \[Impact\]                        \[Value\]
      2 \[Issue\]   \[Impact\]                        \[Value\]

### 1.3.2 Objectives

Define a measurable objective for each identified issue. Each objective
should explain the improvement the proposed system is expected to
achieve.

    Issue No. Objective
  ----------- ----------------------------------
            1 \[Objective addressing Issue 1\]
            2 \[Objective addressing Issue 2\]

### 1.3.3 Requirements

Identify the essential requirements that every proposed solution must
satisfy. These may include functional, security, privacy, usability,
data integrity, and compliance requirements.

### 1.3.4 Constraints

Identify the limitations that may affect project development or
operation, such as:

-   Budget limitations.
-   Submission and deployment deadlines.
-   Available team skills and resources.
-   Required or restricted technologies.
-   Data availability and privacy restrictions.
-   Institutional, legal, or technical restrictions.

## 1.4 Feasibility Study

Evaluate whether the proposed project is practical and achievable.
Discuss reasonable alternatives within each feasibility area, compare
their advantages and disadvantages, and justify the preferred option.

### 1.4.1 Technical Feasibility

Evaluate whether the required technologies, infrastructure, technical
skills, and development tools are available.

Discuss alternatives such as:

-   Different frontend and backend technologies.
-   Different database technologies.
-   Available hosting and deployment options.
-   Building the system from scratch versus adapting an existing
    solution.

Explain the selected technical approach and why it is feasible.

### 1.4.2 Operational Feasibility

Evaluate whether the proposed system will work effectively in its
intended environment and whether its users and stakeholders are likely
to adopt it.

Discuss alternatives such as:

-   The proposed automated system versus the current manual process.
-   A centralized solution versus separate departmental solutions.
-   Different user workflows or operating procedures.

Explain how the selected approach addresses user needs and operational
challenges.

### 1.4.3 Economic Feasibility

Estimate the costs and expected benefits of the project. Include
development costs, operational costs, maintenance costs, and tangible
and intangible benefits.

Discuss reasonable alternatives, such as different technology or hosting
options, and compare their financial implications.

Include, where applicable:

-   Development cost breakdown.
-   Annual operational cost analysis.
-   Tangible and intangible benefits.
-   Cost-benefit analysis.
-   Net Present Value (NPV).
-   Return on Investment (ROI).
-   Payback period.

State the assumptions, discount rate, and calculation method used.

### 1.4.4 Schedule Feasibility

Evaluate whether the project can be completed within the available time.

Include:

-   Estimated duration of each project phase.
-   Task dependencies.
-   Critical milestones.
-   Available team capacity.
-   Risks that may affect the schedule.

Discuss alternatives such as reducing the scope, changing task
priorities, or adding resources if the original schedule is not
achievable.

### 1.4.5 Legal Feasibility

Identify applicable laws, regulations, licenses, contractual
obligations, and institutional policies.

Discuss relevant alternatives for handling data, user consent,
intellectual property, and software licensing. Explain how the selected
solution will comply with applicable requirements.

## 1.5 Recommended Solution and Expected Project Deliverables

Describe the recommended solution and explain why it is the most
suitable alternative based on the feasibility study.

List the expected deliverables, such as:

-   Software Requirements Specification (SRS).
-   Structured Analysis models, including Data Flow Diagrams (DFDs).
-   Object-Oriented Analysis and Design (OOAD) models, including UML
    diagrams.
-   Database design and Entity-Relationship Diagram (ERD).
-   User interface mockups or wireframes.
-   Functional software prototype, if required or included as a bonus.
-   User documentation and final project report.

## 1.6 Project Scope

Define the boundaries of the project.

Include:

-   **In Scope:** Features, workflows, users, integrations, and
    deliverables included in the project.
-   **Out of Scope:** Features, integrations, and activities explicitly
    excluded from the project.
-   **Assumptions:** Conditions assumed to be true during planning and
    development.
-   **Dependencies:** External resources, systems, approvals, or
    activities on which the project depends.

## 1.7 Local and Global Impact of the Proposed Solution

Discuss the expected impact of the proposed solution at both local and
global levels.

Consider:

-   Benefits to local users, organizations, industries, or communities.
-   Potential improvements in efficiency, accessibility, and service
    quality.
-   Alignment with international standards and best practices.
-   Opportunities for broader adoption or future expansion.
-   Potential social, economic, educational, or environmental effects,
    where relevant.

------------------------------------------------------------------------

# 2.0 Project Management Plan

## 2.1 Project Organization

Describe the project team structure and explain how the team is
organized.

Include an organizational chart showing the project supervisor, team
leader (if applicable), and team members.

## 2.2 Roles and Responsibilities

Define the responsibilities of each team member and any other project
participants.

  Team Member   Assigned Role   Main Responsibilities
  ------------- --------------- -----------------------
  \[Name\]      \[Role\]        \[Responsibilities\]
  \[Name\]      \[Role\]        \[Responsibilities\]

## 2.3 Software Process Model

Identify and explain the software development process model selected for
the project.

Discuss why the selected model is appropriate for the project's scope,
requirements, team structure, risks, and schedule. Briefly compare it
with relevant alternatives.

## 2.4 Project Environment

Describe the environment in which the project will be planned,
developed, tested, and deployed.

Include:

-   **Procedures:** Development workflow, coding standards, review
    procedures, testing procedures, and documentation practices.
-   **Tools:** Project management, communication, version control,
    diagramming, and testing tools.
-   **Hardware Resources:** Development computers, servers, and other
    required equipment.
-   **Software Resources:** Operating systems, IDEs, frameworks,
    libraries, databases, and deployment tools.
-   **Development Environment:** Local, staging, and production
    environments, where applicable.

## 2.5 Work Breakdown Structure (WBS)

Break the project into manageable tasks and subtasks. Present the WBS as
a hierarchical diagram or structured table.

For each major task or work package, specify:

1.  **Task Description:** What work must be completed?
2.  **Deliverables and Milestones:** What outputs or completion points
    are expected?
3.  **Required Resources:** Skills, team members, hardware, and software
    needed.
4.  **Dependencies:** Tasks or approvals that must be completed first.
5.  **Constraints:** Time, budget, technical, or other limitations.

A suggested WBS task-description table:

  -----------------------------------------------------------------------------------------------------------------
  WBS ID     Task / Work   Description       Deliverable /     Required        Dependencies       Constraints
             Package                         Milestone         Resources                          
  ---------- ------------- ----------------- ----------------- --------------- ------------------ -----------------
  1.0        \[Task\]      \[Description\]   \[Deliverable\]   \[Resources\]   \[Dependencies\]   \[Constraints\]

  1.1        \[Subtask\]   \[Description\]   \[Deliverable\]   \[Resources\]   \[Dependencies\]   \[Constraints\]
  -----------------------------------------------------------------------------------------------------------------

## 2.6 Project Schedule

Present the project schedule using:

-   **Gantt Chart:** Shows tasks, durations, start and end dates,
    dependencies, and milestones.
-   **PERT Diagram:** Shows task dependencies and estimated durations,
    and identifies the critical path where applicable.

Explain the assumptions used to estimate task durations.

## 2.7 Assigning Team Members to Tasks

Map each WBS task to the team members responsible for completing it.

  WBS ID   Task       Responsible Member(s)   Supporting Member(s)
  -------- ---------- ----------------------- ----------------------
  \[ID\]   \[Task\]   \[Name(s)\]             \[Name(s)\]

## 2.8 Monitoring and Controlling Mechanisms

Explain how project progress, schedule, cost, scope, and quality will be
monitored and controlled.

Include:

-   Progress tracking and status reporting.
-   Planned Value (PV), Earned Value (EV), and Actual Cost (AC), where
    applicable.
-   Schedule Performance Index (SPI) and Cost Performance Index (CPI).
-   Schedule and cost variance analysis.
-   Corrective actions when performance deviates from the plan.
-   **Schedule Expediting:** Explain how delays will be addressed,
    including options such as fast-tracking, crashing, task
    reprioritization, or scope reduction. Discuss the impact of each
    option on cost, quality, and risk.

## 2.9 Risk Analysis

Identify project risks, analyze their likelihood and impact, prioritize
them, and define mitigation and response strategies.

Use a **Fishbone (Ishikawa) Diagram** to identify potential root causes
of the main project problem or risk. Organize causes into relevant
categories, such as People, Process, Technology, Resources, and
Environment.

After the diagram, provide mitigation strategies for the
highest-priority risks.

  ------------------------------------------------------------------------------------------------------------
  Risk ID    Risk          Root Cause  Likelihood            Impact                Priority       Mitigation /
             Description                                                                          Response
  ---------- ------------- ----------- --------------------- --------------------- -------------- ------------
  R1         \[Risk\]      \[Cause\]   \[Low/Medium/High\]   \[Low/Medium/High\]   \[Priority\]   \[Action\]

  R2         \[Risk\]      \[Cause\]   \[Low/Medium/High\]   \[Low/Medium/High\]   \[Priority\]   \[Action\]
  ------------------------------------------------------------------------------------------------------------

## 2.10 Communication Plan

Describe how team members, the supervisor, and other stakeholders will
communicate and collaborate.

Specify:

-   Communication channels and tools.
-   Meeting frequency and purpose.
-   Progress-reporting procedures.
-   How decisions and action items will be documented.
-   How issues and conflicts will be escalated.
-   Responsibilities for communicating with stakeholders.

  --------------------------------------------------------------------------------
  Communication   Participants       Channel / Tool Frequency       Responsible
  Activity                                                          Person
  --------------- ------------------ -------------- --------------- --------------
  Team meeting    \[Participants\]   \[Tool\]       \[Frequency\]   \[Name\]

  Progress update \[Participants\]   \[Tool\]       \[Frequency\]   \[Name\]
  --------------------------------------------------------------------------------

------------------------------------------------------------------------

# 3.0 Software Requirements Specification (SRS)

## 3.1 System Overview and Context Diagram

Introduce the system and define its boundary.

Provide a **Context Diagram** showing:

-   The system as a single process.
-   External actors and external systems.
-   Main data flows entering and leaving the system.
-   The system boundary.

Explain the interactions shown in the diagram.

## 3.2 System Stakeholders and Requirement Sources

Identify all stakeholder types and explain how requirements were
collected or will be validated.

Potential requirement-gathering methods include:

-   **Interviews:** Direct discussions with users, clients, supervisors,
    or subject-matter experts.
-   **Questionnaires:** Structured questions used to collect feedback
    from a group of users.
-   **Document Analysis:** Reviewing existing forms, procedures,
    policies, reports, and related documentation.
-   **Observation:** Studying how users currently perform relevant
    tasks.
-   **Prototyping:** Using mockups or interactive prototypes to obtain
    feedback and clarify requirements.

For each method, state whether it was actually used. Do not claim that
interviews, questionnaires, or observations were conducted unless they
took place.

  -----------------------------------------------------------------------
  Stakeholder             Interest /              Requirement Sources or
                          Responsibility          Elicitation Method
  ----------------------- ----------------------- -----------------------
  \[Stakeholder\]         \[Description\]         \[Method(s)\]

  -----------------------------------------------------------------------

## 3.3 User Requirements

Describe users' high-level needs in clear, non-technical language.

Requirements may be expressed as:

-   User stories.
-   User goals.
-   Usage scenarios.

Suggested user-story format:

> As a **\[user role\]**, I want **\[capability\]** so that
> **\[benefit\]**.

Assign a unique identifier to each user requirement (for example,
UR-01).

## 3.4 Use Case Model

Describe the system's functionality from the perspective of its actors.

### 3.4.1 Use Case Diagrams

Provide use case diagrams that show:

-   System boundary.
-   Actors.
-   Use cases.
-   Associations between actors and use cases.
-   Include and extend relationships, where applicable.

Use clear names and ensure that every diagram matches the textual use
case descriptions.

### 3.4.2 Textual Use Case Descriptions

Provide a structured description for each important use case.

Suggested format:

  Field               Description
  ------------------- ---------------------------------------------------
  Use Case ID         \[UC-01\]
  Use Case Name       \[Name\]
  Primary Actor       \[Actor\]
  Supporting Actors   \[Actors, if any\]
  Description         \[Purpose of the use case\]
  Preconditions       \[Conditions that must be true before it starts\]
  Trigger             \[Event that starts the use case\]
  Main Success Flow   \[Numbered steps\]
  Alternative Flows   \[Alternative paths\]
  Exception Flows     \[Error or failure paths\]
  Postconditions      \[System state after completion\]

## 3.5 Functional Requirements Specification

Specify what the system must do.

Write each requirement in a clear, testable, and unambiguous format.
Assign a unique identifier to each requirement (for example, FR-01).

Suggested format:

> **FR-01:** The system shall \[specific behavior\].

For each requirement, include a description, priority, and acceptance
criteria where appropriate.

  ---------------------------------------------------------------------------
  Requirement ID    Requirement       Priority              Acceptance
                    Description                             Criteria
  ----------------- ----------------- --------------------- -----------------
  FR-01             The system shall  \[High/Medium/Low\]   \[Testable
                    \[behavior\].                           condition\]

  ---------------------------------------------------------------------------

## 3.6 Data Requirements

Describe the main data entities, their purpose, important attributes,
and conceptual relationships.

This section should present a conceptual view of the data. The detailed
database structure, keys, constraints, and physical schema will be
documented in Section 5.3.

## 3.7 Non-Functional Requirements

Specify the quality attributes and operational conditions the system
must satisfy. Make requirements measurable wherever possible.

### 3.7.1 Performance

Define expected response times, processing times, throughput, and
supported concurrent usage, where applicable.

### 3.7.2 Dependability (Reliability and Availability)

Define expectations for system reliability, availability, fault
handling, data recovery, backup, and recovery procedures.

### 3.7.3 Security

Define requirements for authentication, authorization, data protection,
privacy, secure communication, audit logging, and protection against
unauthorized access.

### 3.7.4 Usability

Define requirements for ease of learning, navigation, consistency,
accessibility, error messages, and user satisfaction.

### 3.7.5 Operational and Environmental Constraints

Specify supported operating systems, browsers, devices, deployment
environments, network requirements, and other operational limitations.

### 3.7.6 Maintainability and Supportability

Define expectations for code organization, documentation, modularity,
logging, testing, configuration, and future maintenance.

## 3.8 Requirements Traceability Matrix (RTM) --- Optional

Provide a matrix mapping user requirements to use cases and functional
requirements. This helps ensure that user needs are covered by the
system specification.

  -----------------------------------------------------------------------
  User Requirement  Use Case ID(s)    Functional        Verification
  ID                                  Requirement ID(s) Method
  ----------------- ----------------- ----------------- -----------------
  UR-01             UC-01             FR-01, FR-02      \[Test / Review /
                                                        Inspection\]

  -----------------------------------------------------------------------

## 3.9 Requirements Validation and Review Summary

Summarize how requirements were reviewed and validated to ensure they
are:

-   Correct and aligned with stakeholder needs.
-   Complete and sufficiently detailed.
-   Consistent and free from contradictions.
-   Feasible within project constraints.
-   Testable and unambiguous.
-   Reviewed and approved by the appropriate stakeholders.

Describe the validation methods used, such as requirements walkthroughs,
prototype reviews, mockup demonstrations, or stakeholder feedback.
Record outstanding issues and decisions.

------------------------------------------------------------------------

# 4.0 System Analysis

## 4.1 Structured Analysis

Analyze the system using structured analysis techniques. Include the
diagrams and supporting descriptions required to explain system
processes and data flows.

### 4.1.1 Level 0 Data Flow Diagram (DFD)

Provide the Level 0 DFD (also known as the context-level DFD) showing
the system as a single process, its external entities, and the main data
flows.

Ensure that the diagram is consistent with the context diagram in
Section 3.1.

### 4.1.2 Level 1 Data Flow Diagrams (DFDs)

Decompose the main system process into major subprocesses.

Show:

-   Processes.
-   External entities.
-   Data stores.
-   Data flows.

Ensure that the Level 1 diagrams are balanced with the Level 0 DFD.
Provide additional levels only when necessary.

### 4.1.3 Data Dictionary

Define the data elements, data structures, data stores, and data flows
used in the DFDs.

  Name       Type                         Description       Data Elements / Structure
  ---------- ---------------------------- ----------------- ---------------------------
  \[Name\]   \[Flow / Store / Element\]   \[Description\]   \[Details\]

### 4.1.4 Process Specifications

Describe the detailed logic of the processes shown in the DFDs,
especially processes that cannot be fully understood from the diagrams
alone.

Use structured English, decision tables, decision trees, or pseudocode
as appropriate.

## 4.2 Object-Oriented Analysis

Model the system's behavior and conceptual structure independently of
implementation details.

### 4.2.1 Activity Diagrams

Provide activity diagrams for important workflows. Show activities,
decisions, parallel actions where applicable, and the flow from start to
completion.

### 4.2.2 System Sequence Diagrams

Provide System Sequence Diagrams (SSDs) showing interactions between
external actors and the system as a black box.

Focus on the sequence of system events and responses for important
scenarios.

### 4.2.3 Analysis Class Diagram

Provide an analysis-level class diagram showing the main conceptual
classes, their responsibilities, attributes where appropriate, and
relationships.

Avoid implementation-specific details such as programming-language
methods, database types, or framework classes.

### 4.2.4 Problem Domain Class Diagram

Model the important real-world concepts in the problem domain and the
relationships among them.

Include relevant multiplicities and associations. Keep the model focused
on the domain rather than software implementation details.

------------------------------------------------------------------------

# 5.0 System Design

## 5.1 System Architecture Design

Describe the system's architecture at the component or module level.

Include:

-   Selected architectural style and justification.
-   Main system components or modules.
-   Responsibilities of each component.
-   Interactions and communication between components.
-   Selected technology stack.
-   External services or integrations, if applicable.
-   Deployment architecture, where relevant.

Provide an architecture diagram and explain its main elements.

## 5.2 Object-Oriented Design

Translate the analysis models into detailed design models that can guide
implementation.

### 5.2.1 Design Class Diagram

Provide the design-level class diagram, including:

-   Classes and interfaces.
-   Attributes with suitable types and visibility.
-   Methods and operations.
-   Relationships, multiplicities, and navigability where applicable.
-   Inheritance, composition, and aggregation where relevant.

### 5.2.2 Sequence Diagrams

Provide design-level sequence diagrams showing interactions between
software objects or components.

Include method calls, messages, return flows, and relevant alternative
or exception paths.

### 5.2.3 Classes and Components Design

Describe the detailed design of important classes and components.

Include, where applicable:

-   Class specifications and responsibilities.
-   Important attributes and methods.
-   State diagrams for objects with meaningful lifecycle states.
-   Component interfaces and provided/required services.
-   Dependencies between components.
-   Important design decisions and patterns.

## 5.3 Database Design

Describe how system data will be structured, stored, and related.

Include both the logical data model and the physical database model,
where applicable.

### 5.3.1 Entity-Relationship Diagram (ERD)

Provide an ERD showing the main entities, attributes, primary keys,
foreign keys, and relationships.

Include appropriate cardinalities and participation constraints.

### 5.3.2 Object-to-ER Mapping

Explain how the object-oriented design classes and relationships are
mapped to relational database tables.

Discuss how inheritance, associations, and collections are represented,
where applicable.

### 5.3.3 Physical Database Schema

Provide the physical database schema, including:

-   Table definitions.
-   Column names and data types.
-   Primary keys and foreign keys.
-   Unique, not-null, and check constraints.
-   Indexes.
-   Referential integrity rules.
-   Other relevant database constraints.

Include SQL DDL or schema definitions where appropriate.

## 5.4 Graphical User Interface (GUI) Design

Provide mockups or wireframes for the system's major screens.

For each major screen, describe:

-   Its purpose and intended user.
-   Main interface elements.
-   User actions and navigation.
-   Relevant validation and error states.
-   How the screen supports the related use cases.

Also describe the overall user flow and interaction design. Highlight
accessibility, responsive behavior, consistency, and usability
considerations.

------------------------------------------------------------------------

# 6.0 Implementation (Bonus)

> This section is included when a working prototype or implementation is
> part of the project submission.

## 6.1 Development Environment

Describe the tools and environment used to implement and test the
system.

Include programming languages, frameworks, IDEs, libraries, version
control tools, database software, and deployment tools.

## 6.2 System Architecture Implementation

Explain how the planned architecture was implemented.

Describe the implemented modules, their responsibilities, communication
mechanisms, and any differences from the original design.

## 6.3 Frontend Implementation

Describe the frontend implementation, including:

-   Main pages and components.
-   Routing and navigation.
-   State management, where applicable.
-   Form handling and validation.
-   Communication with backend services.
-   Responsive and accessibility features.

Include relevant screenshots.

## 6.4 Backend Implementation

Describe the backend implementation, including:

-   Main services and modules.
-   API endpoints.
-   Business logic.
-   Authentication and authorization.
-   Input validation and error handling.
-   Security and audit mechanisms.

Include relevant API examples or screenshots where appropriate.

## 6.5 Database Implementation

Describe the implemented database, including:

-   Tables and relationships.
-   Constraints and indexes.
-   Data initialization or seed scripts.
-   Database access mechanisms.
-   Sample data used for testing.

Include relevant screenshots or schema extracts.

------------------------------------------------------------------------

# 7.0 User Manual (Bonus)

> This section is included when a working prototype is submitted. It
> should help a new user install, access, and operate the system.

## 7.1 System Requirements

List the hardware, software, operating system, browser, network, and
account requirements needed to use the system.

## 7.2 Installation Instructions

Explain how to install, configure, and run the system, if installation
is required.

Include prerequisites, configuration steps, environment variables where
appropriate, and troubleshooting guidance.

## 7.3 How to Use the System

Provide step-by-step instructions for the main user workflows.

Include screenshots with captions. Organize the instructions by user
role or feature where appropriate.

## 7.4 Known Issues and Limitations

List known bugs, incomplete features, unsupported scenarios, and other
limitations of the submitted version.

## 7.5 Future Enhancements

Describe realistic improvements or additional features that could be
implemented in future versions.

------------------------------------------------------------------------

# 8.0 References

List all sources used in the project, including books, academic papers,
standards, official documentation, websites, and software tools.

Use **one consistent referencing style throughout the document: IEEE or
APA**. Follow the selected style's rules for in-text citations and the
reference list.

Do not list sources that were not actually consulted. Cite diagrams,
models, standards, data, and externally sourced statements where
appropriate.

------------------------------------------------------------------------

# Final Submission Checklist

-   [ ] Cover page includes the project title, all student names and
    IDs, and supervisor.
-   [ ] Version control and revision history are complete.
-   [ ] AI Use Declaration accurately describes the team's use of AI
    tools.
-   [ ] Executive Summary is complete.
-   [ ] Table of Contents is updated.
-   [ ] List of Figures and List of Tables are updated.
-   [ ] Naming conventions, terms, and acronyms are defined.
-   [ ] All required sections are included or marked as not applicable
    with justification.
-   [ ] Feasibility alternatives are discussed in every feasibility
    subsection.
-   [ ] Project management plan includes WBS, Gantt chart, PERT diagram,
    assignments, monitoring, risks, and communication plan.
-   [ ] SRS requirements are clear, uniquely identified, and testable.
-   [ ] Diagrams are readable, numbered, titled, and consistent with one
    another.
-   [ ] Analysis models are separated from implementation-level design
    models.
-   [ ] Database design includes an ERD and physical schema where
    applicable.
-   [ ] Implementation and user manual sections are completed if the
    bonus prototype is submitted.
-   [ ] References use one consistent IEEE or APA style.
-   [ ] Spelling, grammar, numbering, formatting, and cross-references
    have been reviewed.
