# AI usage log

One entry per meaningful use.

  --------------------------------------------------------------------------------------------------------------
  Date         Member     Tool and  Purpose         Prompt summary  Kept               Modified (how) Rejected
                          model                                                                       (why)
  ------------ ---------- --------- --------------- --------------- ------------------ -------------- ----------
                                                                                                      

  30/11/2026   Abdullah   Claude    Integration     Asked it to     Kept the 18 test   After that     None so
                          Code      testing, defect study the       case rows          review:        far.
                          (Claude   investigation   repo's test     (TC-APP-009 to     TC-APP-017 now 
                          Sonnet    and bug         style and a     018, TC-POS-008 to also cites     
                          5.5)      reproduction    teammate's unit 011, TC-USR-006 to APP-03 (two    
                                    for the APP,    tests, write    009), their        active         
                                    USR and POS     integration     expected results   applications   
                                    modules         tests (Spring   and the            for one        
                                                    context,        traceability       posting);      
                                                    WireMock        matrix, after a    TC-POS-009 now 
                                                    Engine, MockMvc review done by     also cites     
                                                    with real       Claude (Claude     COM-02         
                                                    security) from  Opus 5.5) on       (suspended     
                                                    the             01/12/2026: each   company's      
                                                    requirements,   row was compared   postings       
                                                    investigate and with the           hidden) and    
                                                    reproduce       Requirements       accepts not    
                                                    suspected       document and the   found or       
                                                    defects, look   Portal source.     access denied, 
                                                    for more        Interpretations    since no       
                                                    issues, run the confirmed: a       requirement    
                                                    tests and draft withdrawn          fixes which;   
                                                    issues, without application is not TC-POS-011     
                                                    changing vendor active (APP-02     precondition   
                                                    code or git     lists the active   now says the   
                                                    history.        states); reports   posting is     
                                                                    are                OPEN, as       
                                                                    Coordinator-only   POS-05         
                                                                    because they hold  requires;      
                                                                    other companies'   TC-USR-006 now 
                                                                    and students' data also cites     
                                                                    (USR-05); lockout  ADM-02;        
                                                                    must ignore case   TC-APP-014     
                                                                    and spaces because notes that the 
                                                                    login itself trims 10 s Engine    
                                                                    and lower-cases    read timeout   
                                                                    the username;      is the         
                                                                    STU-04 is the      Portal's own   
                                                                    right ID for the   setting, not a 
                                                                    document and       requirement.   
                                                                    transcript rules   TC-POS-009     
                                                                    (TC-APP-013 and    expected       
                                                                    draft 22). Kept    result notes   
                                                                    the 9 Java test    that 404 or    
                                                                    files after        access denied  
                                                                    reading each one   both satisfy   
                                                                    against its row:   POS-04;        
                                                                    every test method  TC-POS-011     
                                                                    named in the       notes that the 
                                                                    matrix exists and  accepted       
                                                                    checks what the    offers are set 
                                                                    row says, and the  up as seats    
                                                                    TC-USR-007 test    taken = 2.     
                                                                    first proves that  Traceability   
                                                                    COORD really logs  matrix gained  
                                                                    in to the coord    rows for       
                                                                    account. The tests APP-03, ADM-02 
                                                                    were not re-run in and COM-02.    
                                                                    that review, so                   
                                                                    the Actual result                 
                                                                    column still comes                
                                                                    from the 30/11                    
                                                                    run. The issue                    
                                                                    drafts were not                   
                                                                    part of that                      
                                                                    review.                           
  --------------------------------------------------------------------------------------------------------------

## Reflection
