package com.example.data.offline

import com.example.model.PhraseCategory
import com.example.model.QuickDrill
import com.example.model.RoleplayOption
import com.example.model.RoleplayScenario
import com.example.model.RoleplayTurn

object OfflineScenariosData {

    val quickDrills: List<QuickDrill> = listOf(
        QuickDrill(
            id = "qd_01",
            focusArea = "Concrete Hold Point Pushback",
            prompt = "A contractor calls at 4:30 PM wanting to pour a tie-beam before the pre-pour rebar inspection because the concrete truck is already on the way.",
            contractorQuote = "\"Engineer, the mixer is ten minutes from the gate. Everything is tied nicely—just let us pour and sign the RFI tomorrow morning!\"",
            choices = listOf(
                RoleplayOption(
                    id = "a",
                    label = "Allow pour with photos",
                    toneTag = "Too Soft",
                    replyText = "Okay, take lots of photos and send them on WhatsApp so I can sign tomorrow.",
                    coachingFeedback = "Photos cannot substitute a physical Hold Point inspection for cover, stirrup spacing, and cleanliness. You expose yourself and the consulting firm to structural liability.",
                    isOptimal = false
                ),
                RoleplayOption(
                    id = "b",
                    label = "Hold the pour professionally",
                    toneTag = "Firm & Professional",
                    replyText = "I understand the truck is en route, but pre-pour inspection is a mandatory ITP Hold Point. Do not discharge until I physically inspect and sign the pour card; any unapproved pour will be rejected at your cost.",
                    coachingFeedback = "Excellent! You acknowledge the logistical urgency without compromising the contract hold point, and clearly state the contractual consequence.",
                    isOptimal = true
                ),
                RoleplayOption(
                    id = "c",
                    label = "Shout at the foreman",
                    toneTag = "Too Aggressive",
                    replyText = "Are you crazy? You never follow rules on this site! Send the truck away or I'll cancel your contract.",
                    coachingFeedback = "Emotional escalation damages working authority and gives the contractor grounds to complain about unreasonable conduct.",
                    isOptimal = false
                )
            ),
            takeaway = "Always acknowledge urgency calmly, cite the ITP Hold Point, and state the contractual risk ('at your sole risk and cost').",
            persianTip = "نکته کاربردی: هرگز به خاطر رسیدن میکسر بتن از نقطه توقف (Hold Point) کوتاه نیایید. با لحن آرام و حقوقی بگویید بتن‌ریزی بدون تایید کتبی با ریسک و هزینه پیمانکار است."
        ),
        QuickDrill(
            id = "qd_02",
            focusArea = "IPC Quantity Discrepancy",
            prompt = "During IPC #05 review, the Contractor's Quantity Surveyor claims 100% completion for Pier P2 concrete, even though NCR-014 for honeycombing is still open.",
            contractorQuote = "\"The concrete is already poured and standing there! Why are you cutting USD 24,000 from our IPC? Our cash flow is tight.\"",
            choices = listOf(
                RoleplayOption(
                    id = "a",
                    label = "Explain withholding & release path",
                    toneTag = "Firm & Professional",
                    replyText = "I appreciate cash flow matters, so let's close NCR-014 quickly. Until the approved grout repair is completed and signed off, the non-conforming portion is withheld—and we will release it in full in the next IPC.",
                    coachingFeedback = "Spot on. Tying payment release directly to NCR closure motivates immediate rectification while staying strictly contractual.",
                    isOptimal = true
                ),
                RoleplayOption(
                    id = "b",
                    label = "Certify 100% on verbal promise",
                    toneTag = "Too Soft",
                    replyText = "Alright, since you promise to repair it next week, I'll approve 100% this time.",
                    coachingFeedback = "Once paid in full, you lose financial leverage and violate the Employer's trust by certifying non-conforming works.",
                    isOptimal = false
                ),
                RoleplayOption(
                    id = "c",
                    label = "Reject the entire IPC",
                    toneTag = "Too Aggressive",
                    replyText = "Your whole IPC is dishonest. I am rejecting the entire certificate and returning it unpaid.",
                    coachingFeedback = "Rejecting undisputed items unfairly violates FIDIC payment principles. Withhold only the affected non-conforming value.",
                    isOptimal = false
                )
            ),
            takeaway = "Withhold specifically for the open NCR item and clearly communicate how soon it will be released upon sign-off.",
            persianTip = "نکته مالی: در صورت‌وضعیت (IPC) کل پرداخت را بدون دلیل رد نکنید؛ دقیقاً مبلغ بخش دارای عدم انطباق (NCR) را تا رفع نقص معلق (withhold) کنید."
        ),
        QuickDrill(
            id = "qd_03",
            focusArea = "Daily Report Headcount Audit",
            prompt = "The contractor's daily report claims 45 workers and 2 excavators worked a full shift, whereas your site log shows 24 workers and 1 idle excavator.",
            contractorQuote = "\"Oh, maybe the other workers were in the steel yard or arrived after your morning walk. Just sign the daily report so we can file it.\"",
            choices = listOf(
                RoleplayOption(
                    id = "a",
                    label = "Sign with a quick note",
                    toneTag = "Too Soft",
                    replyText = "Okay, I'll sign it today, just try to make it more accurate tomorrow.",
                    coachingFeedback = "Inflated daily reports become evidence in future EOT or prolongation cost claims. Never sign inaccurate contemporary records.",
                    isOptimal = false
                ),
                RoleplayOption(
                    id = "b",
                    label = "Return for correction with site log",
                    toneTag = "Firm & Professional",
                    replyText = "I cannot endorse figures that don't match our joint site observations. Please revise the manpower and active plant columns to reflect actual hours on site—or attach gate attendance sheets for verification.",
                    coachingFeedback = "Strong supervision practice! Requiring verifiable gate sheets protects contemporary records without accusing anyone of lying.",
                    isOptimal = true
                ),
                RoleplayOption(
                    id = "c",
                    label = "Accuse them of falsification",
                    toneTag = "Too Aggressive",
                    replyText = "You are faking numbers every day to cheat the client later!",
                    coachingFeedback = "Direct accusations provoke defensiveness. Stick to factual discrepancies ('does not tally with our site headcount').",
                    isOptimal = false
                )
            ),
            takeaway = "Daily reports are legal contemporary records. Always reconcile manpower and idle vs. active equipment before signing.",
            persianTip = "گزارش‌های روزانه مدرک حقوقی برای ادعاهای بعدی پیمانکار هستند. از عبارت حرفه‌ای 'does not tally with our site headcount' استفاده کنید."
        )
    )

    val scenarios: List<RoleplayScenario> = listOf(
        RoleplayScenario(
            id = "sc_concrete_pour",
            title = "Concrete Pour Without Cube Results & Curing Gap",
            category = PhraseCategory.CONCRETE_REBAR,
            difficulty = "Intermediate",
            estimatedMinutes = 4,
            contextSummary = "You are supervising a 3-span highway bridge. The Contractor's Site Manager wants immediate permission to pour the Pier P4 cap beam today, even though 7-day cube results for the lower column are missing and curing on Pier P3 was neglected.",
            contractorRole = "Contractor Site Manager (Tariq)",
            objective = "Hold the pour until mandatory QA/QC checks pass, address the curing non-compliance, and agree on a clear path forward without personal conflict.",
            keyVocab = listOf("Hold Point", "7-day cube test", "curing regime", "NCR", "sole risk and cost"),
            turns = listOf(
                RoleplayTurn(
                    turnNumber = 1,
                    contractorLine = "Good morning Engineer. Our concrete pump is already booked for 2 PM for Pier P4 cap beam. Please sign the pour permit now—the lab will email the lower column cube results tonight.",
                    situationCue = "The contractor is applying commercial pressure (booked pump) to bypass a mandatory prerequisite.",
                    options = listOf(
                        RoleplayOption(
                            id = "sc1_t1_a",
                            label = "Approve conditionally on verbal promise",
                            toneTag = "Too Soft",
                            replyText = "Alright, since the pump is already booked, go ahead and pour, just make sure the lab emails me tonight.",
                            coachingFeedback = "Once the cap beam is poured over an unverified column, any strength failure becomes catastrophic to rectify.",
                            isOptimal = false
                        ),
                        RoleplayOption(
                            id = "sc1_t1_b",
                            label = "Hold the pour & state exact requirements",
                            toneTag = "Firm & Professional",
                            replyText = "Good morning Tariq. I understand the pump booking cost, but per our ITP we cannot release the Pier P4 cap beam pour until the 7-day compressive strength report for the column is submitted and verified.",
                            coachingFeedback = "Clear, calm, and contractual. You acknowledge their constraint while enforcing the ITP Hold Point.",
                            isOptimal = true
                        ),
                        RoleplayOption(
                            id = "sc1_t1_c",
                            label = "Blame their planning harshly",
                            toneTag = "Too Aggressive",
                            replyText = "That's your bad planning! Don't come begging me at the last minute when you never do lab tests on time.",
                            coachingFeedback = "Personal criticism escalates tension unnecessarily. Stay objective and reference the ITP.",
                            isOptimal = false
                        )
                    ),
                    modelProfessionalReply = "Good morning Tariq. I understand you have the pump scheduled, but under our approved ITP, verified 7-day cube results for the supporting column are a prerequisite before releasing the cap beam pour. Please get the lab to issue the signed test report by noon so we can review it.",
                    persianCoachingNote = "پاسخ استاندارد: ابتدا هزینه یا برنامه پیمانکار را درک کنید (I understand...) اما بلافاصله پیش‌نیاز ITP را یادآوری کنید و یک زمان عملی (by noon) بدهید.",
                    speakingPrompt = "Read the model reply aloud slowly, stressing 'approved ITP', 'prerequisite', and 'signed test report'."
                ),
                RoleplayTurn(
                    turnNumber = 2,
                    contractorLine = "Okay, I'll chase the lab right now. By the way, we removed the wet hessian from Pier P3 this morning because the crew needed it for the abutment—the concrete is already 3 days old, it's hard enough!",
                    situationCue = "The contractor admits to stopping curing early (spec requires 7 continuous days).",
                    options = listOf(
                        RoleplayOption(
                            id = "sc1_t2_a",
                            label = "Instruct immediate re-curing & log record",
                            toneTag = "Firm & Professional",
                            replyText = "Three days is well below the specified 7-day curing duration. Please reinstate wet hessian and polythene sheeting on Pier P3 immediately—or apply approved curing compound. We will record this in the site log, and any repeat will trigger a formal NCR.",
                            coachingFeedback = "Great balance: immediate corrective instruction + practical alternative + clear escalation warning.",
                            isOptimal = true
                        ),
                        RoleplayOption(
                            id = "sc1_t2_b",
                            label = "Accept 3 days of curing",
                            toneTag = "Too Soft",
                            replyText = "Well, if it's already hard, just spray it with water once this afternoon.",
                            coachingFeedback = "Intermittent spraying causes thermal shock and compromises durability and cover zone strength.",
                            isOptimal = false
                        ),
                        RoleplayOption(
                            id = "sc1_t2_c",
                            label = "Order immediate demolition",
                            toneTag = "Too Aggressive",
                            replyText = "You ruined Pier P3! Demolish the whole pier immediately!",
                            coachingFeedback = "Demolition without testing or proportionality is contractually indefensible and undermines credibility.",
                            isOptimal = false
                        )
                    ),
                    modelProfessionalReply = "Three days does not comply with the 7-day continuous curing specification. Please re-wrap Pier P3 with wet hessian and polythene sheeting within the hour. I'm logging a Site Observation today; if curing lapses again, we will issue a formal NCR and require non-destructive testing.",
                    persianCoachingNote = "بجای واکنش هیجانی، دقیقاً به مشخصات فنی (7-day continuous curing specification) ارجاع دهید و مهلت اصلاح فوری (within the hour) بدهید.",
                    speakingPrompt = "Practice saying 'continuous curing specification' and 'within the hour' with steady, calm intonation."
                ),
                RoleplayTurn(
                    turnNumber = 3,
                    contractorLine = "Fair enough, I'll put extra burlap on P3 right now. If the lab sends passing cube results by 12:30 PM, can you inspect the P4 rebar cover at 1:00 PM so we don't lose the whole day?",
                    situationCue = "The contractor is cooperating and asking for a fair inspection window.",
                    options = listOf(
                        RoleplayOption(
                            id = "sc1_t3_a",
                            label = "Refuse to cooperate",
                            toneTag = "Too Aggressive",
                            replyText = "No, you missed the 24-hour notice window, so wait until Monday.",
                            coachingFeedback = "Being unnecessarily rigid when safety and quality can be verified harms teamwork and could be cited as unreasonable obstruction.",
                            isOptimal = false
                        ),
                        RoleplayOption(
                            id = "sc1_t3_b",
                            label = "Confirm conditional inspection & checklists",
                            toneTag = "Firm & Professional",
                            replyText = "Yes, I'll be at Pier P4 at 1:00 PM provided the signed cube report is in my inbox and your QA engineer has already checked rebar cover, spacer blocks, and formwork cleanliness. If everything passes, we will release the pour.",
                            coachingFeedback = "Masterful Resident Engineer leadership! Cooperative on schedule, zero compromise on quality.",
                            isOptimal = true
                        ),
                        RoleplayOption(
                            id = "sc1_t3_c",
                            label = "Agree without conditions",
                            toneTag = "Too Soft",
                            replyText = "Sure, I'll sign it at 1 PM no problem.",
                            coachingFeedback = "Never promise sign-off before physically inspecting cover, spacers, and cleanliness.",
                            isOptimal = false
                        )
                    ),
                    modelProfessionalReply = "Yes, I will meet your QA engineer at Pier P4 at 1:00 PM, subject to receiving the signed 7-day cube report beforehand and verifying rebar cover, spacer blocks, and clean formwork on site. Once compliant, we'll sign the pour permit promptly.",
                    persianCoachingNote = "عبارت 'subject to receiving...' (مشروط به دریافت...) یکی از کاربردی‌ترین ساختارها برای همکاری سازنده بدون دادن قول بی‌قیدوشرط است.",
                    speakingPrompt = "Deliver the closing reply confidently, emphasizing 'subject to receiving' and 'once compliant'."
                )
            )
        ),

        RoleplayScenario(
            id = "sc_ipc_dispute",
            title = "Disputing Inflated IPC Quantities & Unapproved VO",
            category = PhraseCategory.PAYMENTS_CLAIMS,
            difficulty = "Intermediate",
            estimatedMinutes = 5,
            contextSummary = "Monthly Interim Payment Certificate (IPC #07) review meeting. The Contractor's QS has claimed 1,850 m³ of structural backfill (your joint survey shows 1,420 m³) plus an unapproved USD 32,000 Variation item for dewatering.",
            contractorRole = "Contractor Commercial Manager (David)",
            objective = "Certify only jointly measured compliant quantities, reject the unsubstantiated variation cleanly, and avoid delaying the undisputed portion of the IPC.",
            keyVocab = listOf("joint measurement sheet", "Bill of Quantities", "Variation Order", "substantiation", "interim valuation"),
            turns = listOf(
                RoleplayTurn(
                    turnNumber = 1,
                    contractorLine = "We submitted IPC #07 for USD 410,000 three days ago. Your draft valuation cuts 430 cubic meters from our backfill item! Those trucks definitely dumped that material.",
                    situationCue = "Contractor uses truck-count estimates instead of neat-line compacted survey measurements.",
                    options = listOf(
                        RoleplayOption(
                            id = "sc2_t1_a",
                            label = "Cite BOQ measurement method (neat lines)",
                            toneTag = "Firm & Professional",
                            replyText = "Under the BOQ Method of Measurement, structural backfill is paid strictly by compacted volume within neat lines confirmed by joint pre- and post-surveys—not loose truck counts. Our joint survey supports 1,420 m³.",
                            coachingFeedback = "Precise and unarguable! Referring directly to the BOQ Method of Measurement ends subjective arguments.",
                            isOptimal = true
                        ),
                        RoleplayOption(
                            id = "sc2_t1_b",
                            label = "Split the difference informally",
                            toneTag = "Too Soft",
                            replyText = "Okay, let's meet halfway at 1,635 m³ so we don't argue.",
                            coachingFeedback = "Never 'split the difference' on measurable civil quantities—auditors and the Employer require verifiable survey backup.",
                            isOptimal = false
                        ),
                        RoleplayOption(
                            id = "sc2_t1_c",
                            label = "Zero out the entire backfill item",
                            toneTag = "Too Aggressive",
                            replyText = "Since your numbers don't match, I'm putting zero for backfill this month.",
                            coachingFeedback = "Withholding verified work (1,420 m³) is unfair and exposes the Employer to late-payment interest claims.",
                            isOptimal = false
                        )
                    ),
                    modelProfessionalReply = "Per the BOQ Method of Measurement, backfill is certified by compacted in-place volume within neat lines based on signed joint cross-sections, not loose truck tallies. We are certifying the verified 1,420 m³ now, and we can re-measure any disputed chainage jointly for IPC #08.",
                    persianCoachingNote = "در بحث‌های مالی، همیشه به 'Method of Measurement' (نحوه متره و برآورد قرارداد) و 'joint cross-sections' (پروفیل‌های برداشت مشترک) استناد کنید.",
                    speakingPrompt = "Practice articulating 'compacted in-place volume within neat lines' clearly and steadily."
                ),
                RoleplayTurn(
                    turnNumber = 2,
                    contractorLine = "Fine, we'll re-survey Chainage 0+800 next week. What about the USD 32,000 dewatering claim? The groundwater was way higher than we expected—we had to run four pumps for two weeks!",
                    situationCue = "Contractor includes an unapproved Variation item directly inside the monthly IPC.",
                    options = listOf(
                        RoleplayOption(
                            id = "sc2_t2_a",
                            label = "Explain contractual VO/Claim process",
                            toneTag = "Firm & Professional",
                            replyText = "Dewatering is included in the excavation BOQ rates unless unforeseeable physical conditions are proven under the Contract. Without an approved Variation Order or Engineer's determination, we cannot certify it in IPC #07.",
                            coachingFeedback = "Exact contractual discipline! Separates IPC certification from formal claim evaluation.",
                            isOptimal = true
                        ),
                        RoleplayOption(
                            id = "sc2_t2_b",
                            label = "Pay half on account",
                            toneTag = "Too Soft",
                            replyText = "I'll include USD 15,000 on account so you can cover pump fuel.",
                            coachingFeedback = "Certifying an unauthorized variation without Employer approval exceeds a Resident Engineer's authority.",
                            isOptimal = false
                        ),
                        RoleplayOption(
                            id = "sc2_t2_c",
                            label = "Dismiss without hearing facts",
                            toneTag = "Too Aggressive",
                            replyText = "Forget it, groundwater is always your problem, don't ever send claims like this.",
                            coachingFeedback = "Sounding dismissive ignores contractual rights to submit a formal notice if site conditions genuinely diverged from the geotechnical report.",
                            isOptimal = false
                        )
                    ),
                    modelProfessionalReply = "Under the Contract, routine dewatering is deemed included in the excavation rates. We cannot certify USD 32,000 in IPC #07 without an approved Variation Order. If you consider the groundwater level unforeseeable compared to the geotechnical report, please submit a formal claim with contemporary pump logs for separate evaluation.",
                    persianCoachingNote = "جمله 'is deemed included in the BOQ rates' (در نرخ‌های فهرست بها منظور شده است) کلیدی‌ترین عبارت برای رد ادعاهای اضافه بدون مجوز است.",
                    speakingPrompt = "Speak the phrase 'deemed included in the excavation rates' and 'separate evaluation' aloud."
                ),
                RoleplayTurn(
                    turnNumber = 3,
                    contractorLine = "Alright, we will submit a formal technical substantiation for the dewatering separately. Can you issue the certified IPC #07 by Thursday so our subcontractors get paid?",
                    situationCue = "Commercial tension has eased; contractor wants timely issuance of undisputed amounts.",
                    options = listOf(
                        RoleplayOption(
                            id = "sc2_t3_a",
                            label = "Commit to timely certification with clean breakdown",
                            toneTag = "Firm & Professional",
                            replyText = "Yes. Send the revised summary sheet removing the unapproved VO and aligning backfill to 1,420 m³ by tomorrow noon, and we will issue the certified IPC #07 with our full reconciliation breakdown by Thursday.",
                            coachingFeedback = "Professional, transparent, and fair—keeps the project moving while maintaining full audit trail.",
                            isOptimal = true
                        ),
                        RoleplayOption(
                            id = "sc2_t3_b",
                            label = "Delay certification indefinitely",
                            toneTag = "Too Aggressive",
                            replyText = "We have 28 days under the contract, so we'll take our time.",
                            coachingFeedback = "Needlessly delaying undisputed payments hurts site progress and morale.",
                            isOptimal = false
                        ),
                        RoleplayOption(
                            id = "sc2_t3_c",
                            label = "Promise immediate bank transfer",
                            toneTag = "Too Soft",
                            replyText = "Don't worry, the money will be in your bank on Thursday.",
                            coachingFeedback = "As Consultant, you certify the IPC—the Employer executes payment. Never promise bank transfer dates.",
                            isOptimal = false
                        )
                    ),
                    modelProfessionalReply = "Certainly. Once you submit the updated valuation aligning backfill to the verified 1,420 m³ and removing the unapproved variation line, we will complete our check and issue certified IPC #07 along with the reconciliation sheet to the Employer by Thursday.",
                    persianCoachingNote = "همیشه تفاوت بین 'certify the IPC' (تایید صورت‌وضعیت توسط مشاور) و 'make payment' (پرداخت توسط کارفرما) را دقیق رعایت کنید.",
                    speakingPrompt = "Read the closing confirmation cleanly, stressing 'reconciliation sheet' and 'issue certified IPC'."
                )
            )
        ),

        RoleplayScenario(
            id = "sc_schedule_slip",
            title = "Addressing a 14-Day Schedule Slip in Weekly Progress Meeting",
            category = PhraseCategory.MEETINGS_NEGOTIATION,
            difficulty = "Intermediate",
            estimatedMinutes = 4,
            contextSummary = "Weekly Site Progress Meeting #18 with the Employer's Representative listening in. The Contractor is 14 days behind on the critical path (Substructure Pile Caps) and blames minor drawing comments.",
            contractorRole = "Contractor Project Manager (Elena)",
            objective = "Challenge the inaccurate delay attribution calmly, enforce a resource-loaded recovery program, and record clear action items in the Minutes of Meeting.",
            keyVocab = listOf("critical path", "baseline program", "resource-loaded recovery plan", "action item", "Minutes of Meeting"),
            turns = listOf(
                RoleplayTurn(
                    turnNumber = 1,
                    contractorLine = "As shown in our progress slide, Pile Caps 3 and 4 slipped by two weeks mainly because the Consultant took time reviewing our rebar shop drawings.",
                    situationCue = "Contractor is shifting blame for their own mobilization delay in front of the Employer.",
                    options = listOf(
                        RoleplayOption(
                            id = "sc3_t1_a",
                            label = "Correct the record with exact submittal dates",
                            toneTag = "Firm & Professional",
                            replyText = "Let's check the Submittal Log for accuracy. Shop drawing Rev 00 was submitted 11 days late by the Contractor and returned with comments within 5 working days—well inside our 14-day review period. The primary driver of slippage is rebar crew under-resourcing.",
                            coachingFeedback = "Brilliant! Facts and dates beat excuses every time—zero emotion, complete authority.",
                            isOptimal = true
                        ),
                        RoleplayOption(
                            id = "sc3_t1_b",
                            label = "Stay silent to avoid awkwardness",
                            toneTag = "Too Soft",
                            replyText = "Okay, let's just move on to the next slide.",
                            coachingFeedback = "Unchallenged statements in progress meetings end up in MoMs and become ammunition for future EOT claims against the Consultant.",
                            isOptimal = false
                        ),
                        RoleplayOption(
                            id = "sc3_t1_c",
                            label = "Argue emotionally in front of the client",
                            toneTag = "Too Aggressive",
                            replyText = "That is completely untrue! Stop blaming us for your incompetent engineering team!",
                            coachingFeedback = "Losing composure in front of the Employer undermines your executive presence as Resident Engineer.",
                            isOptimal = false
                        )
                    ),
                    modelProfessionalReply = "For the accuracy of the minutes, let's verify the Submittal Log: Rev 00 was submitted 11 days behind the baseline schedule and reviewed by our team in 5 working days, well within the contractual 14-day window. The 14-day critical path slip stems from mobilizing only one steel-fixing crew instead of the planned three.",
                    persianCoachingNote = "جمله 'For the accuracy of the minutes...' (برای دقت صورتجلسه...) بسیار حرفه‌ای است و بدون ایجاد دعوا، ادعای نادرست پیمانکار را در جلسه با مستندات اصلاح می‌کند.",
                    speakingPrompt = "Practice saying 'For the accuracy of the minutes' and 'within the contractual 14-day window' calmly."
                ),
                RoleplayTurn(
                    turnNumber = 2,
                    contractorLine = "Alright, we had trouble mobilizing the extra steel fixers, I admit that. Don't worry, we will catch up next month once the weather cools down.",
                    situationCue = "Vague verbal promise ('we will catch up next month') with no concrete numbers.",
                    options = listOf(
                        RoleplayOption(
                            id = "sc3_t2_a",
                            label = "Require a resource-loaded recovery program",
                            toneTag = "Firm & Professional",
                            replyText = "Verbal assurances won't protect the milestone. Please submit a resource-loaded recovery program by Tuesday showing additional crew numbers, extended shift hours, and concrete delivery rates needed to recover the 14 days.",
                            coachingFeedback = "Text-book project control! Translates vague promises into measurable manpower and shift commitments.",
                            isOptimal = true
                        ),
                        RoleplayOption(
                            id = "sc3_t2_b",
                            label = "Accept the verbal promise",
                            toneTag = "Too Soft",
                            replyText = "Great, thanks Elena, we trust you'll catch up next month.",
                            coachingFeedback = "Without a written recovery program and weekly KPIs, a 14-day slip quickly becomes a 2-month delay.",
                            isOptimal = false
                        ),
                        RoleplayOption(
                            id = "sc3_t2_c",
                            label = "Threaten immediate termination",
                            toneTag = "Too Aggressive",
                            replyText = "Next month is too late—we're terminating your contract today!",
                            coachingFeedback = "Empty threats outside the contractual Clause 8.6 / 15.1 notice framework weaken your authority.",
                            isOptimal = false
                        )
                    ),
                    modelProfessionalReply = "We need a concrete plan rather than general assurances. In accordance with Clause 8.6, please submit a resource-loaded recovery program by Tuesday 17:00 detailing the additional steel-fixing crews, formwork sets, and shift hours committed to recover the 14-day critical path delay.",
                    persianCoachingNote = "تفاوت مهندس مقیم حرفه‌ای در درخواست 'resource-loaded recovery program' (برنامه جبرانی مبتنی بر منابع واقعی) بجای قبول وعده‌های کلی است.",
                    speakingPrompt = "Read aloud smoothly, emphasizing 'resource-loaded recovery program' and 'Tuesday 17:00'."
                ),
                RoleplayTurn(
                    turnNumber = 3,
                    contractorLine = "Understood. Our planner will submit the recovery program on Tuesday, and we are onboarding 16 additional steel fixers starting Monday morning.",
                    situationCue = "Time to lock down the commitment formally in the Meeting Minutes.",
                    options = listOf(
                        RoleplayOption(
                            id = "sc3_t3_a",
                            label = "Recap Action Item, Owner & Date for MoM",
                            toneTag = "Firm & Professional",
                            replyText = "Thank you, Elena. Let's record Action Item 18.04 in the MoM: Contractor PM to mobilize 16 additional steel fixers by Monday 07:00 and submit the recovery program by Tuesday 17:00; Consultant to verify headcount daily.",
                            coachingFeedback = "Crisp meeting chairing! Every MoM item needs an ID, owner, measurable deliverable, and deadline.",
                            isOptimal = true
                        ),
                        RoleplayOption(
                            id = "sc3_t3_b",
                            label = "Skip recording in the minutes",
                            toneTag = "Too Soft",
                            replyText = "Sounds good, let's move on.",
                            coachingFeedback = "If it isn't recorded in the MoM with an owner and date, it's easily forgotten by next week.",
                            isOptimal = false
                        ),
                        RoleplayOption(
                            id = "sc3_t3_c",
                            label = "Express sarcasm",
                            toneTag = "Too Aggressive",
                            replyText = "I'll believe those 16 workers when I actually see them.",
                            coachingFeedback = "Sarcasm poisons professional meetings. State 'Consultant will verify headcount daily' neutrally instead.",
                            isOptimal = false
                        )
                    ),
                    modelProfessionalReply = "Thank you, Elena. To capture this clearly in MoM #18, Action Item 18.04: Contractor to mobilize 16 additional steel fixers by Monday 07:00 and submit the recovery program by Tuesday 17:00. Our site team will track daily productivity against the recovery targets.",
                    persianCoachingNote = "برای جمع‌بندی هر موضوع در جلسه از الگوی 'Action Item + Owner + Deliverable + Deadline' استفاده کنید.",
                    speakingPrompt = "Practice chairing the close of the agenda item clearly and concisely."
                )
            )
        ),

        RoleplayScenario(
            id = "sc_compaction_fail",
            title = "Failed Sub-base FDT Before Asphalt Prime Coat",
            category = PhraseCategory.EARTHWORKS,
            difficulty = "Intermediate",
            estimatedMinutes = 4,
            contextSummary = "Highway pavement works at Chainage 2+100 to 2+500. The Field Density Test (FDT) returned 94.2% MDD against the required 98% MDD, yet the subcontractor's prime-coat distributor truck is waiting at the site gate.",
            contractorRole = "Roadworks Superintendent (Hassan)",
            objective = "Stop prime-coat spraying over under-compacted sub-base, direct proper reworking (scarify, water to OMC, re-compact), and agree on fast retesting.",
            keyVocab = listOf("Field Density Test", "98% MDD", "Optimum Moisture Content", "scarify", "prime coat"),
            turns = listOf(
                RoleplayTurn(
                    turnNumber = 1,
                    contractorLine = "Engineer, 94.2% is pretty close to 98%! The prime coat tanker is already heated and waiting. Let us spray today and the asphalt roller will compact the rest later!",
                    situationCue = "Subcontractor claims asphalt rolling will 'fix' weak sub-base compaction.",
                    options = listOf(
                        RoleplayOption(
                            id = "sc4_t1_a",
                            label = "Explain technical risk & hold prime coat",
                            toneTag = "Firm & Professional",
                            replyText = "Four percent below MDD is a major structural shortfall that leads to early rutting and pavement failure—asphalt rolling will not fix an under-compacted sub-base. Hold the prime coat tanker; this section is not released.",
                            coachingFeedback = "Clear engineering rationale + firm instruction. Shows you know pavement engineering deeply.",
                            isOptimal = true
                        ),
                        RoleplayOption(
                            id = "sc4_t1_b",
                            label = "Accept 94.2% to avoid bitumen cooling",
                            toneTag = "Too Soft",
                            replyText = "Okay, since the bitumen is already hot, go ahead and spray this stretch.",
                            coachingFeedback = "Once paved over, an under-compacted sub-base causes premature potholes and costly full-depth reconstruction.",
                            isOptimal = false
                        ),
                        RoleplayOption(
                            id = "sc4_t1_c",
                            label = "Order removal of all aggregate off-site",
                            toneTag = "Too Aggressive",
                            replyText = "Rip out all 400 meters of aggregate and dump it outside the project!",
                            coachingFeedback = "Unless gradation failed, aggregate usually just needs moisture conditioning and re-compaction—not disposal.",
                            isOptimal = false
                        )
                    ),
                    modelProfessionalReply = "94.2% is significantly below the 98% MDD specification and will cause premature rutting under traffic—asphalt compaction cannot compensate for a weak sub-base. Do not apply prime coat on Chainage 2+100 to 2+500 until passing FDT results are achieved.",
                    persianCoachingNote = "در مباحث راه‌سازی، با دلیل فنی کوتاه (premature rutting) توضیح دهید چرا گذشت از تراکم زیر اساس ممکن نیست.",
                    speakingPrompt = "Practice saying '98% MDD specification' and 'premature rutting under traffic'."
                ),
                RoleplayTurn(
                    turnNumber = 2,
                    contractorLine = "So what do you want us to do? We already ran the vibratory roller six times!",
                    situationCue = "The material is visibly too dry—more roller passes won't work without water conditioning.",
                    options = listOf(
                        RoleplayOption(
                            id = "sc4_t2_a",
                            label = "Direct scarifying, OMC conditioning & re-rolling",
                            toneTag = "Firm & Professional",
                            replyText = "The lab sheet shows moisture is 3.5% below Optimum Moisture Content. Scarify the top 200 mm, add water uniformly with a bowser to reach OMC, grade to level, and re-compact before scheduling a witness FDT.",
                            coachingFeedback = "Constructive engineering supervision! Helping diagnose OMC earns respect while holding the spec.",
                            isOptimal = true
                        ),
                        RoleplayOption(
                            id = "sc4_t2_b",
                            label = "Tell them to just do 10 more dry passes",
                            toneTag = "Too Soft",
                            replyText = "Just keep rolling it ten more times and see if it passes.",
                            coachingFeedback = "Rolling dry granular base crushes aggregates without achieving density.",
                            isOptimal = false
                        ),
                        RoleplayOption(
                            id = "sc4_t2_c",
                            label = "Refuse to offer technical clarity",
                            toneTag = "Too Aggressive",
                            replyText = "That's your job to figure out, not mine.",
                            coachingFeedback = "While means and methods belong to the Contractor, pointing out the lab moisture deficit keeps the site constructive.",
                            isOptimal = false
                        )
                    ),
                    modelProfessionalReply = "Your lab sheet shows field moisture is more than 3% below OMC, which is why additional passes didn't raise density. Please scarify the layer, condition it evenly to within ±2% of OMC, re-grade, and re-compact. Once ready, submit a retest RFI and our inspector will witness the FDT.",
                    persianCoachingNote = "اشاره به عدد دقیق آزمایشگاه (3% below OMC) نشان می‌دهد که تسلط فنی کامل دارید.",
                    speakingPrompt = "Speak the technical sequence: 'scarify the layer, condition it to OMC, re-grade, and re-compact'."
                )
            )
        ),

        RoleplayScenario(
            id = "sc_hse_trench",
            title = "Deep Utility Trench Without Shoring (HSE Stop-Work)",
            category = PhraseCategory.HSE_SAFETY,
            difficulty = "Intermediate",
            estimatedMinutes = 3,
            contextSummary = "Morning site walkdown. You spot four pipe-layers working inside a 2.6-meter-deep vertical trench in sandy soil with zero shoring, no access ladder, and excavated spoil piled right at the edge.",
            contractorRole = "Site Foreman (Rami)",
            objective = "Exercise Stop-Work Authority calmly and decisively, get workers out safely immediately, and mandate shoring and spoil setback before resumption.",
            keyVocab = listOf("Stop-Work Authority", "imminent hazard", "trench shoring", "spoil setback", "access ladder"),
            turns = listOf(
                RoleplayTurn(
                    turnNumber = 1,
                    contractorLine = "Don't worry Engineer, it's only a 20-minute job to join two pipes! The soil looks dry and stable, we'll be out right away.",
                    situationCue = "Classic 'only 20 minutes' safety shortcut in an unshored 2.6m trench.",
                    options = listOf(
                        RoleplayOption(
                            id = "sc5_t1_a",
                            label = "Exercise immediate Stop-Work Authority",
                            toneTag = "Firm & Professional",
                            replyText = "Rami, stop work immediately and bring all four workers out of the trench right now. At 2.6 meters in sandy soil with spoil at the edge, a collapse takes one second—not twenty minutes. No one re-enters until shoring, a ladder, and a 1-meter spoil setback are in place.",
                            coachingFeedback = "Life-saving clarity! Immediate, unambiguous, zero negotiation on imminent life-safety hazards.",
                            isOptimal = true
                        ),
                        RoleplayOption(
                            id = "sc5_t1_b",
                            label = "Let them finish the 20 minutes",
                            toneTag = "Too Soft",
                            replyText = "Okay, hurry up and finish in 15 minutes, then bring shoring tomorrow.",
                            coachingFeedback = "Never compromise on imminent collapse hazards. Even 1 minute in an unshored 2.6m trench can be fatal.",
                            isOptimal = false
                        ),
                        RoleplayOption(
                            id = "sc5_t1_c",
                            label = "Walk away and email later",
                            toneTag = "Too Soft",
                            replyText = "I will send your HSE manager an email when I get back to the site office.",
                            coachingFeedback = "An email later does not save lives right now. Intervene immediately on site.",
                            isOptimal = false
                        )
                    ),
                    modelProfessionalReply = "Stop work right now, Rami—get every worker out of that trench immediately. A 2.6-meter vertical cut in sandy soil with spoil stacked on the rim is an imminent collapse hazard. I am exercising Stop-Work Authority until trench boxes are installed, spoil is pulled back at least 1 meter, and an access ladder is secured.",
                    persianCoachingNote = "در خطرات جانی فوری (imminent hazard) تعارف ممنوع است: ابتدا تخلیه فوری نفرات، سپس اعلام شرایط دقیق بازگشت به کار.",
                    speakingPrompt = "Practice delivering this command firmly, clearly, and without shouting."
                ),
                RoleplayTurn(
                    turnNumber = 2,
                    contractorLine = "Okay, the men are out. I've called the loader to pull the spoil back and bring the steel trench box. Do we have to file an incident report since nobody got hurt?",
                    situationCue = "Foreman asks whether to skip formal HSE documentation.",
                    options = listOf(
                        RoleplayOption(
                            id = "sc5_t2_a",
                            label = "Require formal HSE observation & toolbox talk",
                            toneTag = "Firm & Professional",
                            replyText = "Yes. We will log an HSE Unsafe Condition / Stop-Work Notice, and your HSE officer must hold a 10-minute toolbox talk on excavation safety before I clear the trench box for re-entry.",
                            coachingFeedback = "Strong safety culture—ensures systemic prevention rather than a one-time fix.",
                            isOptimal = true
                        ),
                        RoleplayOption(
                            id = "sc5_t2_b",
                            label = "Skip paperwork to be friendly",
                            toneTag = "Too Soft",
                            replyText = "No need to report it since you fixed it quickly.",
                            coachingFeedback = "Unreported critical violations hide systemic risks and leave no audit trail for the Employer.",
                            isOptimal = false
                        )
                    ),
                    modelProfessionalReply = "Yes—thank you for clearing the trench promptly. We will record a formal HSE Stop-Work Notice, and once the shoring, ladder, and setback are verified and your HSE Officer conducts a brief toolbox talk with the crew, we will lift the hold and let you resume safely.",
                    persianCoachingNote = "همکاری سریع سرپرست را تایید کنید (thank you for clearing...) اما ثبت رسمی HSE و برگزاری Toolbox Talk را الزامی نگه دارید.",
                    speakingPrompt = "Read smoothly with steady leadership tone, stressing 'HSE Stop-Work Notice' and 'toolbox talk'."
                )
            )
        )
    )
}
