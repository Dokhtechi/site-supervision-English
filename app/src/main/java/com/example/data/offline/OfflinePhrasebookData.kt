package com.example.data.offline

import com.example.model.PhraseCategory
import com.example.model.SitePhrase

object OfflinePhrasebookData {
    val phrases: List<SitePhrase> = listOf(
        // 1. Concrete & Rebar
        SitePhrase(
            id = "cr_01",
            category = PhraseCategory.CONCRETE_REBAR,
            term = "Concrete Cover & Spacer Blocks",
            pronunciationGuide = "KON-kreet KUV-er / SPAY-ser bloks",
            exampleSentence = "Please check the concrete cover at the bottom mat before we sign off the pour permit; several spacer blocks are displaced.",
            persianNote = "پوشش بتنی میلگرد و اسپیسر — قبل از صدور مجوز بتن‌ریزی، میزان کاور و چیدمان اسپیسرها باید چک شود.",
            diplomaticPhrasing = "Could your steel fixers verify the cover along Grid B? A few spacers appear to have shifted during fixing.",
            firmPhrasing = "Pour approval is on hold until the specified 50 mm cover is achieved and verified with approved heavy-duty spacer blocks."
        ),
        SitePhrase(
            id = "cr_02",
            category = PhraseCategory.CONCRETE_REBAR,
            term = "Slump Test & Batching Ticket",
            pronunciationGuide = "SLUMP test / BACH-ing TIK-it",
            exampleSentence = "Before discharging the transit mixer, show me the batching ticket timestamp and run a slump test at the chute.",
            persianNote = "آزمایش اسلامپ و برگه بچینگ — برای کنترل زمان حمل، نسبت آب به سیمان و روانی بتن قبل از تخلیه.",
            diplomaticPhrasing = "Let's check the batching docket and confirm the slump falls within the approved mix design range before pumping.",
            firmPhrasing = "Do not discharge this truck. The batching time exceeds the 90-minute limit and the slump is out of tolerance—reject the load."
        ),
        SitePhrase(
            id = "cr_03",
            category = PhraseCategory.CONCRETE_REBAR,
            term = "Lap Splice & Development Length",
            pronunciationGuide = "LAP splays / di-VEL-up-ment length",
            exampleSentence = "The lap splices on the column starter bars are not staggered as required by the approved shop drawings.",
            persianNote = "اورلپ (وصله پوششی) و طول مهاری میلگرد — در ستون‌ها وصله‌ها معمولاً باید به صورت یک‌درمیان (staggered) اجرا شوند.",
            diplomaticPhrasing = "Can we review Detail 4 on the shop drawing together? The lap splices here appear aligned in a single section.",
            firmPhrasing = "Rebar fixing is rejected in this zone. Re-arrange the lap splices to match the 50d development length and staggering shown on the drawings."
        ),
        SitePhrase(
            id = "cr_04",
            category = PhraseCategory.CONCRETE_REBAR,
            term = "Curing Compound & Wet Hessian",
            pronunciationGuide = "KYOO-ring KOM-pownd / wet HESH-un",
            exampleSentence = "Exposed slab concrete must be kept continuously moist with wet hessian and polythene sheeting for at least seven days.",
            persianNote = "ماده عمل‌آوری (کیورینگ) و گونی خیس — برای جلوگیری از ترک‌های جمع‌شدگی پلاستیک و رسیدن به مقاومت طرح.",
            diplomaticPhrasing = "Given today's wind and ambient temperature, please mobilize wet hessian immediately after final troweling.",
            firmPhrasing = "Curing has been neglected on Pier P3 since yesterday. Rectify immediately; repeated non-compliance will result in an NCR and core testing at your cost."
        ),
        SitePhrase(
            id = "cr_05",
            category = PhraseCategory.CONCRETE_REBAR,
            term = "Honeycombing & Cold Joint",
            pronunciationGuide = "HUN-ee-kom-ing / kohld joynt",
            exampleSentence = "Insufficient vibration left visible honeycombing at the base of the shear wall; do not patch it until we inspect and approve a repair method statement.",
            persianNote = "کرموشدگی (شن‌نمود) و درز سرد بتن — هرگز به پیمانکار اجازه ندهید بدون بازدید مشاور و روش ترمیم تاییدشده، کرموشدگی را ملات‌مالی کند.",
            diplomaticPhrasing = "Please leave the honeycombed area untouched so our structural engineer can assess the depth and agree on a proper repair procedure.",
            firmPhrasing = "Stop any cosmetic patching immediately. Submit an NCR response with a non-shrink grout repair method statement for our written approval first."
        ),

        // 2. Earthworks & Compaction
        SitePhrase(
            id = "ew_01",
            category = PhraseCategory.EARTHWORKS,
            term = "Field Density Test (FDT) & MDD",
            pronunciationGuide = "feeld DEN-si-tee test / em-dee-dee",
            exampleSentence = "We cannot release the next embankment lift until the FDT confirms at least 95% of Maximum Dry Density.",
            persianNote = "آزمایش دانسیته درجا و حداکثر چگالی خشک — بدون قبولی لایه فعلی، اجازه ریختن لایه بعدی خاکریزی داده نمی‌شود.",
            diplomaticPhrasing = "Once your lab shares the passing FDT certificates for Chainage 1+200 to 1+400, we'll inspect and clear the next lift.",
            firmPhrasing = "No further fill placement is permitted on this stretch. The FDT failed at 91.4% MDD—scarify, adjust moisture, re-compact, and retest."
        ),
        SitePhrase(
            id = "ew_02",
            category = PhraseCategory.EARTHWORKS,
            term = "Optimum Moisture Content (OMC)",
            pronunciationGuide = "OP-ti-mum MOYS-cher KON-tent",
            exampleSentence = "The sub-base material is visibly too dry to reach compaction; bring a water bowser to condition it close to OMC.",
            persianNote = "رطوبت بهینه خاک — خاک بیش از حد خشک یا خیس به تراکم مطلوب نمی‌رسد.",
            diplomaticPhrasing = "The layer looks slightly below OMC; adding a controlled pass with the water tanker before rolling should help you hit the spec.",
            firmPhrasing = "Stop rolling dry material—you are wasting passes. Condition the full lift depth to within ±2% of OMC before resuming compaction."
        ),
        SitePhrase(
            id = "ew_03",
            category = PhraseCategory.EARTHWORKS,
            term = "Proof Rolling & Soft Spots",
            pronunciationGuide = "proof ROH-ling / soft spots",
            exampleSentence = "During proof rolling with a loaded dump truck, we observed pumping and rutting over two soft spots in the subgrade.",
            persianNote = "غلتک‌زنی آزمایشی (پروف رولینگ) و نقاط سست بستر — مشاهده فرونشست یا پمپاژ خاک نشانه سستی بستر است.",
            diplomaticPhrasing = "Notice the slight deflection near the left shoulder during proof rolling—let's mark out that zone for localized undercut.",
            firmPhrasing = "Subgrade formation is not accepted. Excavate all yielding soft spots to firm strata and backfill with approved granular material."
        ),
        SitePhrase(
            id = "ew_04",
            category = PhraseCategory.EARTHWORKS,
            term = "Lift Thickness & Benching",
            pronunciationGuide = "lift THIK-nes / BEN-ching",
            exampleSentence = "Keep loose lift thickness strictly under 250 mm and cut proper horizontal benches into the existing slope.",
            persianNote = "ضخامت لایه خاکریزی و پله‌بریدگی (بنچینگ) در شیب‌های موجود برای جلوگیری از لغزش.",
            diplomaticPhrasing = "Please grade down this windrow so the loose thickness stays within the 250 mm specification prior to compaction.",
            firmPhrasing = "This lift is over 400 mm thick and unbenched. Re-spread to specified layer thickness immediately; otherwise the entire layer will be rejected."
        ),

        // 3. QA/QC & Testing
        SitePhrase(
            id = "qa_01",
            category = PhraseCategory.QA_QC,
            term = "Inspection & Test Plan (ITP) Hold Point",
            pronunciationGuide = "ai-tee-pee HOHLD poynt",
            exampleSentence = "Pre-pour rebar and formwork inspection is a mandatory Hold Point under the ITP; you cannot proceed without written clearance.",
            persianNote = "نقطه توقف در برنامه بازرسی و آزمایش — پیمانکار حق ندارد بدون تایید کتبی مشاور از Hold Point عبور کند.",
            diplomaticPhrasing = "Just a quick reminder that rebar release is a Hold Point in our ITP, so please issue the RFI at least 24 hours ahead.",
            firmPhrasing = "Proceeding past an ITP Hold Point without written Consultant release is a contract breach. Work executed without clearance is at your sole risk and cost."
        ),
        SitePhrase(
            id = "qa_02",
            category = PhraseCategory.QA_QC,
            term = "Non-Conformance Report (NCR)",
            pronunciationGuide = "non-kon-FOR-mans ri-PORT",
            exampleSentence = "Because the 28-day cube strength fell below C35 requirements, we are issuing a formal NCR requiring root-cause analysis and corrective action.",
            persianNote = "گزارش عدم انطباق — ابزار رسمی مشاور برای ثبت کار غیراستاندارد و الزام به ارائه اقدام اصلاحی.",
            diplomaticPhrasing = "To close this quality deviation properly for the Employer's records, we'll log an NCR so your proposed corrective action is formally documented.",
            firmPhrasing = "We are issuing NCR-042 today. Submit your root-cause analysis and engineering rectification proposal within 48 hours; payment for this element is withheld."
        ),
        SitePhrase(
            id = "qa_03",
            category = PhraseCategory.QA_QC,
            term = "Approved Method Statement & Shop Drawings",
            pronunciationGuide = "ME-thud STAYT-ment / shop DRAW-ingz",
            exampleSentence = "No permanent works may commence on site without an approved Method Statement and 'Approved for Construction' shop drawings.",
            persianNote = "دستورالعمل اجرایی تاییدشده و نقشه‌های کارگاهی مصوب — مبنای قانونی نظارت کارگاهی.",
            diplomaticPhrasing = "Please ensure the site foreman has the latest Rev 03 approved shop drawing on hand before setting out tomorrow morning.",
            firmPhrasing = "Halt work on Zone C immediately. You are building from a superseded Rev 01 drawing without an approved method statement."
        ),
        SitePhrase(
            id = "qa_04",
            category = PhraseCategory.QA_QC,
            term = "Third-Party Calibration & Mill Certificates",
            pronunciationGuide = "kal-i-BRAY-shun / mil ser-TIF-i-kits",
            exampleSentence = "Every steel delivery must be accompanied by heat-number mill test certificates, and the compression machine requires a valid calibration certificate.",
            persianNote = "گواهی کالیبراسیون آزمایشگاه و گواهینامه کارخانه میلگرد (شماره ذوب) برای ردیابی کیفیت مصالح.",
            diplomaticPhrasing = "Could your QA/QC engineer attach the mill certificates matching the bundle tags to today's Material Inspection Request?",
            firmPhrasing = "This rebar consignment is quarantined. Remove uncertified steel from site unless valid mill certificates and independent tensile test reports are produced."
        ),
        SitePhrase(
            id = "qa_05",
            category = PhraseCategory.QA_QC,
            term = "Snag List / Punch List Rectification",
            pronunciationGuide = "SNAG list / PUNCH list",
            exampleSentence = "Taking-Over Certificate will not be recommended until all critical safety and structural items on the snag list are closed out.",
            persianNote = "فهرست نواقص (پانچ لیست) پیش از تحویل موقت پروژه.",
            diplomaticPhrasing = "Let's walk through Building B together on Thursday to verify closed snag items and streamline your Taking-Over handover.",
            firmPhrasing = "Over 40% of the snag list remains open. We will not recommend Taking-Over until every defect is rectified and signed off."
        ),

        // 4. HSE & Safety
        SitePhrase(
            id = "hse_01",
            category = PhraseCategory.HSE_SAFETY,
            term = "Trench Shoring & Edge Protection",
            pronunciationGuide = "trench SHOR-ing / ej pro-TEK-shun",
            exampleSentence = "Any excavation deeper than 1.5 meters requires engineered shoring or proper sloping before personnel enter the trench.",
            persianNote = "مهاربندی ترانشه و حفاظ لبه گودبرداری — خط قرمز ایمنی در گودهای عمیق.",
            diplomaticPhrasing = "For your crew's safety, please install trench boxes and rigid edge barricades before continuing pipe bedding in this cut.",
            firmPhrasing = "Evacuate the trench right now. This is an imminent collapse hazard—no worker re-enters until shoring is installed and inspected by HSE."
        ),
        SitePhrase(
            id = "hse_02",
            category = PhraseCategory.HSE_SAFETY,
            term = "Permit to Work (PTW) & Lifting Plan",
            pronunciationGuide = "PER-mit too werk / LIF-ting plan",
            exampleSentence = "Critical crane lifts require a signed Permit to Work, valid rigger certification, and an approved lifting plan on site.",
            persianNote = "مجوز کار پرخطر و طرح باربرداری جرثقیل — الزامی برای عملیات سنگین و کار در ارتفاع.",
            diplomaticPhrasing = "Before rigging the precast girder, let's verify the signed PTW, crane load chart, and banksman briefing.",
            firmPhrasing = "Stop the lift immediately. There is no approved lifting plan, no exclusion zone, and wind speed is approaching the crane limit."
        ),
        SitePhrase(
            id = "hse_03",
            category = PhraseCategory.HSE_SAFETY,
            term = "PPE Compliance & Housekeeping",
            pronunciationGuide = "pee-pee-ee kom-PLY-ans / HOWS-kee-ping",
            exampleSentence = "Full PPE—hard hat, safety boots, hi-vis vest, and harness above 2 meters—is mandatory, and protruding rebar must be capped.",
            persianNote = "تجهیزات حفاظت فردی و نظم و نظافت کارگاه (از جمله کلاهک‌گذاری میلگردهای انتظار).",
            diplomaticPhrasing = "Please remind the finishing crew to wear chin straps at height and clear loose timber with nails from the walkway.",
            firmPhrasing = "Uncapped starter bars and missing harnesses are zero-tolerance violations. Correct immediately or we will suspend work in Sector 2."
        ),
        SitePhrase(
            id = "hse_04",
            category = PhraseCategory.HSE_SAFETY,
            term = "Stop-Work Authority & Near-Miss Report",
            pronunciationGuide = "stop-werk aw-THOR-i-tee / neer-mis",
            exampleSentence = "Every supervision engineer has full Stop-Work Authority when an unsafe act threatens life; log the near-miss within 24 hours.",
            persianNote = "اختیار توقف کار ایمنی و گزارش شبه‌حادثه.",
            diplomaticPhrasing = "Let's pause this activity for 15 minutes to conduct a toolbox talk and secure the scaffolding toe-boards.",
            firmPhrasing = "I am exercising Stop-Work Authority on Scaffolding Zone 4 due to missing guardrails. Submit a near-miss report before resuming."
        ),

        // 5. Meetings & Negotiation
        SitePhrase(
            id = "mn_01",
            category = PhraseCategory.MEETINGS_NEGOTIATION,
            term = "Critical Path & Recovery Program",
            pronunciationGuide = "KRIT-i-kul path / ri-KUV-er-ee PROH-gram",
            exampleSentence = "Foundation works are now 12 days behind the baseline schedule on the critical path; please submit a realistic recovery program by Monday.",
            persianNote = "مسیر بحرانی زمان‌بندی و برنامه جبرانی تاخیر — درخواست رسمی برای جبران عقب‌ماندگی پروژه.",
            diplomaticPhrasing = "How do you plan to recover the two-week slippage on Pier 4? Let's review crew allocation and shift options in the meeting.",
            firmPhrasing = "Verbal assurances are not sufficient. Under Clause 8.6, submit a resource-loaded recovery program demonstrating how you will regain the critical path."
        ),
        SitePhrase(
            id = "mn_02",
            category = PhraseCategory.MEETINGS_NEGOTIATION,
            term = "Let's Keep This Contractual, Not Personal",
            pronunciationGuide = "kon-TRAK-choo-ul not PER-su-nul",
            exampleSentence = "I understand the pressure you're under, Ahmed, but let's evaluate this strictly against the contract specifications and drawings.",
            persianNote = "جمله طلایی برای کنترل تنش در مذاکرات کارگاهی — تاکید بر قرارداد و مشخصات فنی بدون درگیری شخصی.",
            diplomaticPhrasing = "We both want to deliver this milestone on time—let's check what the contract specification allows so we stay protected.",
            firmPhrasing = "My role as Resident Engineer is to enforce the contract objectively. Let's focus on verifiable facts and test results."
        ),
        SitePhrase(
            id = "mn_03",
            category = PhraseCategory.MEETINGS_NEGOTIATION,
            term = "Assigning Action Items & Deadlines (MoM)",
            pronunciationGuide = "AK-shun AY-temz / DED-laynz",
            exampleSentence = "To record this in the Minutes of Meeting: Contractor's QA Manager to submit the revised asphalt mix design by Wednesday 14:00.",
            persianNote = "تعیین مسئول اقدام و مهلت دقیق در صورتجلسه کارگاهی — هر بند صورتجلسه باید مسئول و تاریخ مشخص داشته باشد.",
            diplomaticPhrasing = "Before we move to the next agenda item, can we confirm who owns this action and a realistic target date?",
            firmPhrasing = "Let the minutes reflect that Contractor committed to mobilizing the second piling rig no later than 15 May; failure to do so will trigger formal notice."
        ),
        SitePhrase(
            id = "mn_04",
            category = PhraseCategory.MEETINGS_NEGOTIATION,
            term = "Subject to Verification & Written Confirmation",
            pronunciationGuide = "SUB-jekt too ver-i-fi-KAY-shun",
            exampleSentence = "Any verbal discussion on site today is strictly for coordination and remains subject to formal review and written confirmation.",
            persianNote = "منوط به بررسی و تایید کتبی — از خودتان در برابر ادعاهای بعدی پیمانکار بر مبنای صحبت شفاهی محافظت کنید.",
            diplomaticPhrasing = "That proposal sounds workable in principle, subject to our design team's written review once you submit the formal RFI.",
            firmPhrasing = "Do not treat this site walk discussion as an instruction. Nothing is authorized until issued in writing by the Engineer."
        ),
        SitePhrase(
            id = "mn_05",
            category = PhraseCategory.MEETINGS_NEGOTIATION,
            term = "Pushback Without Escalating",
            pronunciationGuide = "PUSH-bak with-OWT ES-ka-lay-ting",
            exampleSentence = "I hear your concern about crane standby costs, yet we cannot compromise structural safety or skip mandatory curing intervals.",
            persianNote = "مخالفت قاطع اما محترمانه در برابر فشار پیمانکار — ابتدا حرف طرف مقابل را می‌شنوید (acknowledge)، سپس خط قرمز فنی را اعلام می‌کنید.",
            diplomaticPhrasing = "I appreciate the logistical challenge with the pump schedule, so let's see how we can inspect earlier tomorrow—but we cannot waive the pre-pour checks.",
            firmPhrasing = "Commercial pressure does not override specification compliance. Resolve the snag items first and we will inspect immediately thereafter."
        ),

        // 6. Payments & Claims
        SitePhrase(
            id = "pc_01",
            category = PhraseCategory.PAYMENTS_CLAIMS,
            term = "Interim Payment Certificate (IPC) & BOQ",
            pronunciationGuide = "IN-ter-im PAY-ment / bee-oh-kyoo",
            exampleSentence = "We are certifying IPC #06 based strictly on jointly measured quantities verified against the Bill of Quantities.",
            persianNote = "صورت‌وضعیت موقت و فهرست بها/مقادیر — تایید مالی صرفاً بر اساس اندازه‌گیری مشترک و کار انجام‌شده.",
            diplomaticPhrasing = "Please attach the signed joint measurement sheets for BOQ Item 4.02 so we can include it smoothly in this month's IPC.",
            firmPhrasing = "Unmeasured lump-sum claims in IPC #06 are disallowed. Only jointly measured, QA-approved work will be certified."
        ),
        SitePhrase(
            id = "pc_02",
            category = PhraseCategory.PAYMENTS_CLAIMS,
            term = "Non-Conforming Work Deduction & Withholding",
            pronunciationGuide = "di-DUK-shun / with-HOHL-ding",
            exampleSentence = "An amount of USD 18,500 is withheld from IPC #07 pending closure of NCR-019 on the retaining wall waterproofing.",
            persianNote = "کسورات و تعلیق پرداخت بابت کارهای دارای عدم انطباق — ابزار اهرمی قانونی مشاور برای وادار کردن پیمانکار به اصلاح.",
            diplomaticPhrasing = "Once NCR-019 is inspected and closed next week, the withheld amount will be released in full in the following certificate.",
            firmPhrasing = "Payment for Retaining Wall Section B is withheld in full until the open NCR is rectified and signed off."
        ),
        SitePhrase(
            id = "pc_03",
            category = PhraseCategory.PAYMENTS_CLAIMS,
            term = "Variation Order (VO) & Prior Approval",
            pronunciationGuide = "vair-ee-AY-shun OR-der",
            exampleSentence = "Additional excavation beyond the neat lines shown on the drawings is not eligible for a Variation Order without a prior written Site Instruction.",
            persianNote = "دستور تغییر (الحاقیه/کار جدید) — بدون ابلاغ کتبی قبلی، پیمانکار حق مطالبه هزینه اضافه ندارد.",
            diplomaticPhrasing = "If you believe this soil condition differs from the geotechnical baseline, please submit a formal notice and cost breakdown for assessment.",
            firmPhrasing = "This Variation claim is rejected. Over-excavation resulted from Contractor's method of working and was never instructed by the Engineer."
        ),
        SitePhrase(
            id = "pc_04",
            category = PhraseCategory.PAYMENTS_CLAIMS,
            term = "Extension of Time (EOT) & Contemporary Records",
            pronunciationGuide = "ik-STEN-shun ov taym / kon-TEM-po-rer-ee",
            exampleSentence = "Any Extension of Time claim must demonstrate critical-path impact supported by contemporary site records and timely contractual notice.",
            persianNote = "تمدید مدت پیمان و مستندات هم‌زمان کارگاهی — صرف داشتن تاخیر کافی نیست؛ باید اثر روی مسیر بحرانی با اسناد روزانه ثابت شود.",
            diplomaticPhrasing = "Please substantiate your EOT submission with a Time Impact Analysis linked to the approved baseline schedule.",
            firmPhrasing = "Your EOT claim lacks timely notice under Clause 20.1 and ignores concurrent Contractor delays; it cannot be recommended in its current form."
        ),
        SitePhrase(
            id = "pc_05",
            category = PhraseCategory.PAYMENTS_CLAIMS,
            term = "Retention Money & Material on Site (MOS)",
            pronunciationGuide = "ri-TEN-shun MUN-ee / em-oh-es",
            exampleSentence = "Ensure 10% retention is deducted per the Contract Data, and verify vendor invoices plus safe storage before certifying Material on Site.",
            persianNote = "سپرده حسن انجام کار و مصالح پای کار — تایید مصالح پای کار نیازمند فاکتور معتبر، گواهی کیفیت و انبارداری ایمن است.",
            diplomaticPhrasing = "To certify the delivered reinforcement under MOS, please provide the commercial invoice and proof of ownership transfer.",
            firmPhrasing = "Material on Site claim for the tiles is rejected; the pallets are stored outdoors exposed to damage and lack signed delivery vouchers."
        ),

        // 7. Letters & Formal Notices (including Letter Openers & Closers)
        SitePhrase(
            id = "ln_01",
            category = PhraseCategory.LETTERS_NOTICES,
            term = "Letter Opener: Formal Reference & Purpose",
            pronunciationGuide = "REF-er-ens / PER-pus",
            exampleSentence = "With reference to your letter Ref. CON/2026/114 dated 10 May 2026, please be advised that the submitted shop drawings are returned 'Revise and Resubmit'.",
            persianNote = "شروع استاندارد نامه‌های رسمی مهندسی (عطف به نامه شماره... به اطلاع می‌رساند).",
            diplomaticPhrasing = "Further to our site inspection on 10 May 2026, we write to summarize the technical observations requiring your attention.",
            firmPhrasing = "With reference to Sub-Clause 7.5 of the Conditions of Contract, we hereby give formal notice of rejection regarding the defective works at Grid C.",
            isLetterFormula = true
        ),
        SitePhrase(
            id = "ln_02",
            category = PhraseCategory.LETTERS_NOTICES,
            term = "Letter Opener: Notice of Delay / Discrepancy",
            pronunciationGuide = "NOH-tis ov di-LAY / dis-KREP-un-see",
            exampleSentence = "This letter serves as formal notice that progress on the Stormwater Culvert is critically behind the approved Clause 8.3 program.",
            persianNote = "شروع نامه اخطار تاخیر یا مغایرت — لحن حقوقی، دقیق و مستند به بندهای قرارداد.",
            diplomaticPhrasing = "We wish to draw your urgent attention to a growing variance between planned and actual progress recorded in Monthly Report #05.",
            firmPhrasing = "Take formal notice that your rate of progress is too slow to achieve completion within the Time for Completion.",
            isLetterFormula = true
        ),
        SitePhrase(
            id = "ln_03",
            category = PhraseCategory.LETTERS_NOTICES,
            term = "Site Instruction (SI) Directive Formula",
            pronunciationGuide = "sayt in-STRUK-shun",
            exampleSentence = "In accordance with Sub-Clause 3.3, you are hereby instructed to rectify the misaligned anchor bolts at Pier P2 prior to girder erection.",
            persianNote = "فرمول ابلاغ دستور کار کارگاهی (بدین‌وسیله دستور داده می‌شود...) — شفاف و بدون ابهام.",
            diplomaticPhrasing = "Please treat this correspondence as Site Instruction SI-018 confirming the agreed alignment adjustment at Pier P2.",
            firmPhrasing = "You are hereby instructed to cease work on the affected span and execute remedial measures strictly in accordance with the attached specification.",
            isLetterFormula = true
        ),
        SitePhrase(
            id = "ln_04",
            category = PhraseCategory.LETTERS_NOTICES,
            term = "Reservation of Rights Clause",
            pronunciationGuide = "rez-er-VAY-shun ov rayts",
            exampleSentence = "Nothing in this letter shall be construed as a waiver of the Employer's rights or relief from the Contractor's obligations under the Contract.",
            persianNote = "بند حفظ حقوق کارفرما و عدم سلب مسئولیت پیمانکار — جمله پایانی حیاتی در نامه‌های حساس و مالی.",
            diplomaticPhrasing = "Our review and comments are issued for general conformance and do not relieve the Contractor of its contractual responsibilities.",
            firmPhrasing = "The Employer and the Engineer expressly reserve all rights and remedies under the Contract, including liquidated damages and defect rectification.",
            isLetterFormula = true
        ),
        SitePhrase(
            id = "ln_05",
            category = PhraseCategory.LETTERS_NOTICES,
            term = "Letter Closer: Action Deadline & Sign-Off",
            pronunciationGuide = "AK-shun DED-layn / sayn-of",
            exampleSentence = "Your prompt action and written confirmation within 48 hours of receipt of this letter will be appreciated. Yours faithfully, Resident Engineer.",
            persianNote = "پایان‌بندی حرفه‌ای نامه رسمی با تعیین مهلت پاسخگویی.",
            diplomaticPhrasing = "We look forward to your revised submission by Friday at 15:00 and remain available to clarify any technical points. Best regards,",
            firmPhrasing = "Confirm compliance in writing no later than 12:00 hours on 18 May 2026. Failure to comply will result in formal escalation to the Employer. Yours faithfully,",
            isLetterFormula = true
        ),
        SitePhrase(
            id = "ln_06",
            category = PhraseCategory.LETTERS_NOTICES,
            term = "Daily Report Discrepancy Query",
            pronunciationGuide = "dis-KREP-un-see KWEER-ee",
            exampleSentence = "Upon reviewing Daily Report #142, the reported manpower of 38 steel fixers does not tally with our site headcount of 21.",
            persianNote = "تذکر کتبی بابت مغایرت گزارش روزانه (تعداد نفرات، ماشین‌آلات یا حجم کار ثبت‌شده) با واقعیت کارگاه.",
            diplomaticPhrasing = "Could you please cross-check the manpower table in Daily Report #142? Our site inspector logged 21 steel fixers on Deck B.",
            firmPhrasing = "Daily Report #142 is returned unapproved due to inaccurate manpower and concrete volume figures. Reissue with accurate verified data by tomorrow morning.",
            isLetterFormula = true
        )
    )
}
