(function (root, factory) {
  if (typeof module === 'object' && module.exports) {
    module.exports = factory();
  } else {
    root.GoalEngine = factory();
  }
}(typeof self !== 'undefined' ? self : this, function () {
  'use strict';

  const MONTHS_SHORT = ['JAN', 'FEB', 'MAR', 'APR', 'MAY', 'JUN', 'JUL', 'AUG', 'SEP', 'OCT', 'NOV', 'DEC'];

  function roundToHalf(n) {
    return Math.round((Number(n) || 0) * 2) / 2;
  }

  function roundToStep(n, step) {
    const s = step > 0 ? step : 2.5;
    return Math.round((Number(n) || 0) / s) * s;
  }

  function round1(n) {
    return Math.round((Number(n) || 0) * 10) / 10;
  }

  function round2(n) {
    return Math.round((Number(n) || 0) * 100) / 100;
  }

  function epley(loadKg, reps) {
    const r = Number(reps) || 0;
    const w = Number(loadKg) || 0;
    if (r <= 0 || w <= 0) return 0;
    return r === 1 ? w : w * (1 + r / 30);
  }

  function weightForReps(e1rmKg, reps) {
    const r = Math.max(1, Number(reps) || 1);
    const e = Number(e1rmKg) || 0;
    if (e <= 0) return 0;
    return r === 1 ? e : e / (1 + r / 30);
  }

  function toIso(d) {
    const s = String(d || '').trim();
    if (!s) return '';
    if (/^\d{4}-\d{2}-\d{2}$/.test(s)) return s;
    const m = s.match(/^(\d{1,2})-([A-Za-z]{3})-(\d{4})$/);
    if (m) {
      const mi = MONTHS_SHORT.indexOf(m[2].toUpperCase());
      if (mi >= 0) {
        return `${m[3]}-${String(mi + 1).padStart(2, '0')}-${String(Number(m[1])).padStart(2, '0')}`;
      }
    }
    const dt = new Date(s + 'T00:00:00');
    if (Number.isNaN(dt.getTime())) return '';
    return `${dt.getFullYear()}-${String(dt.getMonth() + 1).padStart(2, '0')}-${String(dt.getDate()).padStart(2, '0')}`;
  }

  function isoToEpochDay(iso) {
    if (!iso || !/^\d{4}-\d{2}-\d{2}$/.test(iso)) return 0;
    const [y, m, d] = iso.split('-').map(Number);
    return Math.floor(Date.UTC(y, m - 1, d) / 86400000);
  }

  function epochDayToDdMonYyyy(day) {
    const dt = new Date(day * 86400000);
    return `${String(dt.getUTCDate()).padStart(2, '0')}-${MONTHS_SHORT[dt.getUTCMonth()]}-${dt.getUTCFullYear()}`;
  }

  function fmtNum(n) {
    if (n === null || n === undefined || Number.isNaN(Number(n))) return '0';
    return String(+(Number(n).toFixed(2)));
  }

  function classifyStrengthTier(exerciseName, relBw) {
    const r = Number(relBw) || 0;
    if (r <= 0) return 'Foundation';
    const lc = String(exerciseName || '').toLowerCase();
    let thresholds = [0.75, 1.0, 1.25, 1.5];
    if (/deadlift/.test(lc)) thresholds = [1.25, 1.65, 2.0, 2.4];
    else if (/squat/.test(lc) && !/split|bulgarian|pistol/.test(lc)) thresholds = [1.0, 1.35, 1.7, 2.05];
    else if (/bench/.test(lc)) thresholds = [0.75, 1.05, 1.35, 1.65];
    else if (/overhead|ohp|military|shoulder press/.test(lc)) thresholds = [0.45, 0.65, 0.85, 1.05];
    else if (/pull.?up|chin.?up|dip/.test(lc)) thresholds = [1.05, 1.25, 1.45, 1.7];
    if (r >= thresholds[3]) return 'Elite';
    if (r >= thresholds[2]) return 'Advanced';
    if (r >= thresholds[1]) return 'Intermediate';
    if (r >= thresholds[0]) return 'Novice';
    return 'Foundation';
  }

  function getWeakPointAccessories(exerciseName, category, allSets, todayDay) {
    const lc = String(exerciseName || '').toLowerCase();
    const cat = String(category || 'Other');
    let recs = [];
    if (/bench|chest press|incline/.test(lc)) {
      recs = [
        { name: 'Weighted Dips', reason: 'Lockout strength & lower-pec drive' },
        { name: 'Close-Grip Bench Press', reason: 'Triceps overload off the mid-range sticking point' },
        { name: 'Overhead Press', reason: 'Anterior delt stability & pressing ceiling' },
      ];
    } else if (/squat/.test(lc)) {
      recs = [
        { name: 'Bulgarian Split Squat', reason: 'Unilateral quad drive & hip stability' },
        { name: 'Romanian Deadlift', reason: 'Posterior chain bracing out of the hole' },
        { name: 'Leg Press', reason: 'High-volume quad hypertrophy with low spinal fatigue' },
      ];
    } else if (/deadlift|rdl|hinge/.test(lc)) {
      recs = [
        { name: 'Romanian Deadlift', reason: 'Hamstring tension & lockout hinge mechanics' },
        { name: 'Good Morning', reason: 'Spinal erector & lumbar resilience' },
        { name: 'Pendlay Row', reason: 'Upper-back tightness off the floor' },
      ];
    } else if (/overhead|ohp|shoulder press/.test(lc)) {
      recs = [
        { name: 'Incline Bench Press', reason: 'Upper-chest & anterior delt drive' },
        { name: 'Tricep Pushdown', reason: 'Overhead lockout triceps strength' },
        { name: 'Lateral Raises', reason: 'Medial delt capacity & shoulder stability' },
      ];
    } else if (/pull.?up|chin.?up|lat/.test(lc)) {
      recs = [
        { name: 'Pendlay Row', reason: 'Mid-back thickness & pulling power' },
        { name: 'Barbell Curl', reason: 'Elbow flexor strength through the top half' },
        { name: 'Face Pulls', reason: 'Scapular retraction & rear-delt balance' },
      ];
    } else if (cat === 'Chest') {
      recs = [
        { name: 'Dips', reason: 'Pressing lockout & lower chest overload' },
        { name: 'Incline Dumbbell Press', reason: 'Upper chest fiber recruitment' },
        { name: 'Tricep Extension', reason: 'Elbow extension strength' },
      ];
    } else if (cat === 'Back') {
      recs = [
        { name: 'Pull Ups', reason: 'Vertical pulling strength & lat width' },
        { name: 'Face Pulls', reason: 'Rear delts & scapular control' },
        { name: 'Hammer Curls', reason: 'Brachialis & grip endurance' },
      ];
    } else if (cat === 'Legs') {
      recs = [
        { name: 'Bulgarian Split Squat', reason: 'Unilateral leg balance & quad drive' },
        { name: 'Leg Curl', reason: 'Knee-flexion hamstring resilience' },
        { name: 'Hyperextension', reason: 'Posterior chain endurance' },
      ];
    } else {
      recs = [
        { name: 'Face Pulls', reason: 'Joint health & upper-back stability' },
        { name: 'Dips', reason: 'Compound upper-body pushing transfer' },
        { name: 'Pull Ups', reason: 'Upper-back pulling balance' },
      ];
    }

    const cutoff28 = todayDay - 28;
    return recs.map((r) => {
      const rLc = r.name.toLowerCase();
      const wkIds = new Set();
      for (const s of (allSets || [])) {
        if (Number(s.reps || 0) <= 0) continue;
        const sLc = String(s.exercise || '').toLowerCase();
        if (sLc === rLc || sLc.includes(rLc.split(' ')[0])) {
          const d = isoToEpochDay(toIso(s.date));
          if (d >= cutoff28) wkIds.add(s.workoutId || s.date);
        }
      }
      const sessionsLast4Weeks = wkIds.size;
      const status = sessionsLast4Weeks >= 3 ? 'Active transfer' : (sessionsLast4Weeks >= 1 ? 'Light support' : 'Missing');
      return { ...r, sessionsLast4Weeks, status };
    });
  }

  function buildRepEquivalenceTable(targetE1rm, isBw, bwKg, step) {
    const repsList = [1, 3, 5, 8, 10, 12];
    return repsList.map((reps) => {
      const totalLoad = weightForReps(targetE1rm, reps);
      const added = isBw ? Math.max(0, roundToStep(totalLoad - bwKg, step)) : roundToStep(totalLoad, step);
      return {
        reps,
        weightKg: added,
        totalLoadKg: round1(totalLoad),
        label: isBw ? (added <= 0 ? 'BW' : `BW+${fmtNum(added)}kg`) : `${fmtNum(added)}kg`,
      };
    });
  }

  function evaluateGoal({
    goal,
    sessions = [],
    allSets = [],
    category = 'Other',
    isBodyweight = false,
    bodyWeightKg = 71.44,
    trainingMode = 'MAINGAIN',
    todayIso = null,
  }) {
    const mode = ['BULK', 'MAINGAIN', 'CUT'].includes(String(trainingMode || '').toUpperCase())
      ? String(trainingMode).toUpperCase()
      : 'MAINGAIN';
    const bwKg = Number(bodyWeightKg) > 0 ? Number(bodyWeightKg) : 71.44;
    const step = (category === 'Arms' || category === 'Shoulders') ? 1.25 : 2.5;
    const nowIso = todayIso || toIso(new Date().toISOString().slice(0, 10));
    const todayDay = isoToEpochDay(nowIso);

    const validSessions = (sessions || []).filter((s) => s.e1rm !== null && s.e1rm > 0);
    const createdIso = toIso(goal.createdDate || '');
    const createdDay = isoToEpochDay(createdIso);
    const sessionsSinceCreation = createdIso
      ? validSessions.filter((s) => toIso(s.date) >= createdIso)
      : [];

    const cutoff90Day = todayDay - 90;
    const recentSessions = validSessions
      .filter((s) => isoToEpochDay(toIso(s.date)) >= cutoff90Day)
      .slice(-4);
    const latestSess = validSessions.length ? validSessions[validSessions.length - 1] : null;

    const allTimeBestE1rm = validSessions.length ? Math.max(...validSessions.map((s) => s.e1rm)) : 0;
    const sinceCreationBest = sessionsSinceCreation.length ? Math.max(...sessionsSinceCreation.map((s) => s.e1rm)) : 0;
    const recentBestE1rm = recentSessions.length
      ? Math.max(...recentSessions.map((s) => s.e1rm))
      : (latestSess ? latestSess.e1rm : 0);

    const baselineE1rm = Number(goal.baselineE1rmKg) > 0
      ? Number(goal.baselineE1rmKg)
      : (recentBestE1rm > 0 ? recentBestE1rm : (latestSess ? latestSess.e1rm : 0));

    const currentBestE1rm = sessionsSinceCreation.length
      ? Math.max(sinceCreationBest, baselineE1rm)
      : (Number(goal.baselineE1rmKg) > 0 ? Number(goal.baselineE1rmKg) : recentBestE1rm);

    const currentLatestE1rm = latestSess ? latestSess.e1rm : currentBestE1rm;

    // Effective target E1RM (with multi-set fatigue multiplier for SETS_REPS)
    let targetE1rm = Number(goal.targetE1rmKg) || 0;
    let targetSummary = '';
    if (goal.goalType === 'SETS_REPS') {
      const tSets = Math.max(1, Number(goal.targetSets) || 3);
      const tReps = Math.max(1, Number(goal.targetReps) || 8);
      const tWt = Number(goal.targetWeightKg) || 0;
      const tLoad = isBodyweight ? bwKg + tWt : tWt;
      const singleSetE1rm = epley(tLoad, tReps);
      const fatigueFactor = 1.0 + (tSets - 1) * 0.012;
      targetE1rm = round1(singleSetE1rm * fatigueFactor);
      targetSummary = `${tSets}×${tReps} @ ${isBodyweight ? (tWt <= 0 ? 'BW' : `BW+${fmtNum(tWt)}kg`) : `${fmtNum(tWt)}kg`}`;
    } else if (goal.goalType === 'RELATIVE_BW') {
      const targetRel = Number(goal.targetRelativeBw) || 1.25;
      targetE1rm = round1(targetRel * bwKg);
      targetSummary = `${fmtNum(targetRel)}× BW (${fmtNum(targetE1rm)}kg)`;
    } else {
      targetE1rm = Number(goal.targetE1rmKg) || 0;
      targetSummary = `${fmtNum(targetE1rm)}kg 1RM`;
    }

    // SETS_REPS qualifying check
    const targetSets = Math.max(1, Number(goal.targetSets) || 3);
    const targetReps = Math.max(1, Number(goal.targetReps) || 8);
    const targetWt = Number(goal.targetWeightKg) || 0;
    let bestQualifyingSets = 0;
    let achievedSetsReps = false;
    if (goal.goalType === 'SETS_REPS') {
      const pool = sessionsSinceCreation.length ? sessionsSinceCreation : recentSessions;
      for (const s of pool) {
        const hit = (s.sets || []).filter((st) => Number(st.reps || 0) >= targetReps && Number(st.weight || 0) >= targetWt - 0.01).length;
        if (hit > bestQualifyingSets) bestQualifyingSets = hit;
        if (hit >= targetSets) achievedSetsReps = true;
      }
    }

    // Progress calculation
    let progressPct = 0;
    if (goal.goalType === 'SETS_REPS') {
      if (achievedSetsReps) {
        progressPct = 100;
      } else {
        const e1rmRatio = targetE1rm > 0 ? Math.min(1, currentBestE1rm / targetE1rm) : 0;
        const setRatio = Math.min(1, bestQualifyingSets / targetSets);
        progressPct = Math.round((e1rmRatio * 0.65 + setRatio * 0.35) * 100);
      }
    } else if (goal.goalType === 'RELATIVE_BW') {
      const currRel = bwKg > 0 ? currentBestE1rm / bwKg : 0;
      const tRel = Number(goal.targetRelativeBw) || 1.25;
      progressPct = tRel > 0 ? Math.min(100, Math.round((currRel / tRel) * 100)) : 0;
    } else {
      progressPct = targetE1rm > 0 ? Math.min(100, Math.round((currentBestE1rm / targetE1rm) * 100)) : 0;
    }

    const achieved = !!goal.achievedDate
      || (goal.goalType === 'SETS_REPS' ? achievedSetsReps : progressPct >= 100);

    const gapKg = round1(Math.max(0, targetE1rm - currentBestE1rm));
    const gainSinceStartKg = round1(currentBestE1rm - baselineE1rm);
    const currentRelBw = bwKg > 0 ? round2(currentBestE1rm / bwKg) : 0;
    const targetRelBw = bwKg > 0 ? round2(targetE1rm / bwKg) : 0;
    const retentionPct = allTimeBestE1rm > 0 && currentLatestE1rm > 0
      ? round1((currentLatestE1rm / allTimeBestE1rm) * 100)
      : 100;
    const strengthTier = classifyStrengthTier(goal.exerciseName, currentRelBw);

    // Frequency & velocity
    const last28 = validSessions.filter((s) => isoToEpochDay(toIso(s.date)) >= todayDay - 28);
    const sessionsPerWeek = round1(last28.length / 4);
    const daysSinceLastSession = latestSess ? Math.max(0, todayDay - isoToEpochDay(toIso(latestSess.date))) : null;

    let velocityKgPerWeek = 0;
    if (recentSessions.length >= 2) {
      const first = recentSessions[0];
      const last = recentSessions[recentSessions.length - 1];
      const spanDays = Math.max(7, isoToEpochDay(toIso(last.date)) - isoToEpochDay(toIso(first.date)));
      velocityKgPerWeek = round2((last.e1rm - first.e1rm) / (spanDays / 7));
    }

    // Plateau detection (mode-aware: Bulk 3 sessions, Maingain 4 sessions, disabled in Cut)
    const plateauWindow = mode === 'BULK' ? 3 : 4;
    let isPlateaued = false;
    if (mode !== 'CUT' && !achieved && validSessions.length >= plateauWindow) {
      const tail = validSessions.slice(-plateauWindow);
      const firstE = tail[0].e1rm;
      const maxTail = Math.max(...tail.map((s) => s.e1rm));
      if (maxTail <= firstE + 0.5) isPlateaued = true;
    }

    const needsFrequency = !achieved && (daysSinceLastSession === null || daysSinceLastSession > 14 || sessionsPerWeek < 0.5);

    // Status
    let status = 'ON_TRACK';
    let statusLabel = 'On Track';
    let statusColor = 'var(--up)';
    if (goal.enabled === false) {
      status = 'PAUSED';
      statusLabel = 'Paused';
      statusColor = 'var(--muted)';
    } else if (achieved) {
      status = 'ACHIEVED';
      statusLabel = 'Achieved';
      statusColor = 'var(--pr)';
    } else if (mode === 'CUT') {
      if (retentionPct >= 95) {
        status = 'CUT_HOLDING';
        statusLabel = `Holding (${Math.round(retentionPct)}%)`;
        statusColor = 'var(--blue)';
      } else {
        status = 'CUT_WATCH';
        statusLabel = `Cut Watch (${Math.round(retentionPct)}%)`;
        statusColor = 'var(--accent)';
      }
    } else if (isPlateaued) {
      status = 'PLATEAU_ALERT';
      statusLabel = 'Plateau Alert';
      statusColor = 'var(--accent)';
    } else if (needsFrequency) {
      status = 'NEEDS_FREQUENCY';
      statusLabel = 'Needs Frequency';
      statusColor = 'var(--muted)';
    } else if (progressPct >= 90) {
      status = 'AHEAD';
      statusLabel = 'Final Push';
      statusColor = 'var(--up)';
    } else if (validSessions.length < 3) {
      status = 'BUILDING';
      statusLabel = 'Building Base';
      statusColor = 'var(--muted)';
    }

    // ETA
    let estimatedWeeksToGoal = null;
    let estimatedTargetDate = null;
    if (achieved) {
      estimatedWeeksToGoal = 0;
      estimatedTargetDate = goal.achievedDate || 'Achieved';
    } else if (mode === 'CUT' && goal.goalType !== 'RELATIVE_BW') {
      estimatedTargetDate = 'Cut Hold Phase';
    } else if (gapKg > 0) {
      const assumedRate = velocityKgPerWeek > 0.2
        ? Math.min(2.5, velocityKgPerWeek)
        : (mode === 'BULK' ? 0.9 : (mode === 'CUT' ? 0.35 : 0.6));
      estimatedWeeksToGoal = Math.max(1, Math.min(52, Math.ceil(gapKg / assumedRate)));
      estimatedTargetDate = epochDayToDdMonYyyy(todayDay + estimatedWeeksToGoal * 7);
    }

    // Working base E1RM for next-session prescription
    const workingBaseE1rm = Math.max(
      currentLatestE1rm || 0,
      currentBestE1rm || 0,
      baselineE1rm || 0,
      targetE1rm * 0.72
    );

    const calcWeight = (pctE1rm, reps) => {
      const total = weightForReps(workingBaseE1rm * pctE1rm, reps);
      return isBodyweight
        ? Math.max(0, roundToStep(total - bwKg, step))
        : Math.max(step, roundToStep(total, step));
    };

    // Methodology & per-set prescription (6 methodologies mirroring GoalEngine.kt)
    let methodology = 'Controlled Micro-Progression';
    let methodologyRationale = 'Steady working-set overload tailored to your recent baseline.';
    let nextSessionFocusCue = 'Move every working rep with clean bar speed and stop 1–2 reps shy of failure.';
    let nextSessionSets = [];

    if (achieved) {
      methodology = 'Consolidation & New Peak Setup';
      methodologyRationale = 'Target achieved — lock in the strength with crisp top sets before setting a higher milestone.';
      const topW = calcWeight(0.96, 5);
      const backW = calcWeight(0.88, 6);
      nextSessionSets = [
        { setNo: 1, role: 'Top Consolidation', weightKg: topW, reps: 5, rpe: '8', note: 'Confirm command of new baseline' },
        { setNo: 2, role: 'Back-Off Volume', weightKg: backW, reps: 6, rpe: '7.5', note: 'Crisp bar speed' },
        { setNo: 3, role: 'Back-Off Volume', weightKg: backW, reps: 6, rpe: '7.5', note: 'Solidify technique' },
      ];
      nextSessionFocusCue = 'Goal achieved! Consolidate this strength cleanly, then raise your target by +2.5–5%.';
    } else if (mode === 'CUT') {
      methodology = 'Cut Heavy Retention';
      methodologyRationale = 'Preserve peak neural strength with heavy low-rep top work and trimmed fatigue volume.';
      const topReps = goal.goalType === 'SETS_REPS' ? Math.min(targetReps, 6) : 4;
      const topW = calcWeight(0.97, topReps);
      const backW = calcWeight(0.90, topReps + 2);
      nextSessionSets = [
        { setNo: 1, role: 'Heavy Retention Top Set', weightKg: topW, reps: topReps, rpe: '8', note: 'Protect top-end load (≥95% peak)' },
        { setNo: 2, role: 'Retention Back-Off', weightKg: backW, reps: topReps + 2, rpe: '7.5', note: 'Keep 2 RIR to avoid deficit fatigue' },
      ];
      nextSessionFocusCue = 'Protect top-set weight first; skip junk back-off sets if deficit fatigue is high.';
    } else if (isPlateaued) {
      methodology = 'DUP Plateau-Breaker Wave';
      methodologyRationale = 'Recent sessions stalled — wave intensity across a heavy top set and moderate-rep volume sets to spark adaptation.';
      const w1 = calcWeight(0.98, 4);
      const w2 = calcWeight(0.92, 6);
      const w3 = calcWeight(0.86, 8);
      nextSessionSets = [
        { setNo: 1, role: 'Heavy Top Wave', weightKg: w1, reps: 4, rpe: '8.5', note: 'Break neural ceiling' },
        { setNo: 2, role: 'Strength-Hypertrophy', weightKg: w2, reps: 6, rpe: '8', note: 'Maintain tight bracing' },
        { setNo: 3, role: 'Volume Wave', weightKg: w3, reps: 8, rpe: '8', note: 'Drive metabolic stimulus' },
      ];
      nextSessionFocusCue = 'Plateau breaker: hit the heavy top set fresh, then drop weight for clean volume reps.';
    } else if (goal.goalType === 'SETS_REPS') {
      methodology = 'Specificity Double-Progression';
      methodologyRationale = `Build directly toward ${targetSummary} by locking in target reps before adding weight.`;
      const w = Math.min(targetWt > 0 ? targetWt : calcWeight(0.96, targetReps), calcWeight(1.02, targetReps));
      const useW = isBodyweight ? Math.max(0, roundToStep(w, step)) : Math.max(step, roundToStep(w, step));
      for (let i = 1; i <= Math.min(5, targetSets); i++) {
        nextSessionSets.push({
          setNo: i,
          role: i === 1 ? 'Lead Specificity Set' : 'Working Set',
          weightKg: useW,
          reps: targetReps,
          rpe: i === targetSets ? '8.5' : '8',
          note: i === 1 ? 'Match target rep cadence' : 'Rest 2–3 min to keep reps crisp',
        });
      }
      nextSessionFocusCue = `Target ${targetSets}×${targetReps} @ ${fmtNum(useW)}kg. Once all sets hit cleanly, add +${step}kg.`;
    } else if (progressPct >= 92) {
      methodology = 'Peaking & Realization Wave';
      methodologyRationale = 'Within 8% of goal — sharpen top-end neural drive with heavy triples and low-fatigue back-offs.';
      const topW = calcWeight(1.01, 3);
      const backW = calcWeight(0.92, 5);
      nextSessionSets = [
        { setNo: 1, role: 'Peaking Top Triple', weightKg: topW, reps: 3, rpe: '8.5', note: 'Test readiness toward 1RM target' },
        { setNo: 2, role: 'Strength Back-Off', weightKg: backW, reps: 5, rpe: '8', note: 'Explosive concentric' },
        { setNo: 3, role: 'Strength Back-Off', weightKg: backW, reps: 5, rpe: '8', note: 'Zero form breakdown' },
      ];
      nextSessionFocusCue = 'Final push: prioritize full rest (3–4 min) before the heavy top triple.';
    } else if (mode === 'BULK') {
      methodology = 'Surplus Hypertrophy-Strength Overload';
      methodologyRationale = 'Leverage caloric surplus with 4 productive sets to push both work capacity and peak E1RM.';
      const topW = calcWeight(1.01, 6);
      const backW = calcWeight(0.93, 8);
      nextSessionSets = [
        { setNo: 1, role: 'Overload Top Set', weightKg: topW, reps: 6, rpe: '8.5', note: 'Push +2.5kg or +1 rep vs last session' },
        { setNo: 2, role: 'Hypertrophy Working', weightKg: backW, reps: 8, rpe: '8', note: 'Controlled eccentric' },
        { setNo: 3, role: 'Hypertrophy Working', weightKg: backW, reps: 8, rpe: '8', note: 'Maintain bar path' },
        { setNo: 4, role: 'Volume Finisher', weightKg: backW, reps: 8, rpe: '8.5', note: 'Leave 1 RIR' },
      ];
      nextSessionFocusCue = 'Bulk surplus: beat last session on Set 1, then accumulate quality volume across sets 2–4.';
    } else {
      methodology = 'Controlled Micro-Progression';
      methodologyRationale = 'Balanced 3-set progression optimizing strength gains without excess systemic fatigue.';
      const topW = calcWeight(1.01, 5);
      const backW = calcWeight(0.93, 7);
      nextSessionSets = [
        { setNo: 1, role: 'Progression Top Set', weightKg: topW, reps: 5, rpe: '8', note: 'Aim for +1 rep or small load bump' },
        { setNo: 2, role: 'Working Set', weightKg: backW, reps: 7, rpe: '8', note: 'Smooth tempo' },
        { setNo: 3, role: 'Working Set', weightKg: backW, reps: 7, rpe: '8', note: 'Stop 1–2 reps before failure' },
      ];
      nextSessionFocusCue = 'Keep technique sharp and aim for a small PR on Set 1.';
    }

    // Warmup ramp-up sets (50% / 70% / 85% of first working set)
    const leadWeight = nextSessionSets[0]?.weightKg || 0;
    const warmupSets = leadWeight > 0 ? [
      { label: 'Warm-up 1 (50%)', weightKg: roundToStep(leadWeight * 0.5, step), reps: 8 },
      { label: 'Warm-up 2 (70%)', weightKg: roundToStep(leadWeight * 0.7, step), reps: 5 },
      { label: 'Warm-up 3 (85%)', weightKg: roundToStep(leadWeight * 0.85, step), reps: 2 },
    ] : [];

    // 4-phase progression roadmap
    const startE = Math.max(currentBestE1rm, baselineE1rm, targetE1rm * 0.7);
    const totalSpan = Math.max(0, targetE1rm - startE);
    const roadmapPhases = [
      {
        phase: 1,
        title: 'Base & Technique',
        weeks: 'Weeks 1–3',
        repScheme: '3–4 × 8–10 @ RPE 7.5',
        targetE1rmKg: round1(startE + totalSpan * 0.25),
        cue: 'Lock in bar path and weekly frequency.',
      },
      {
        phase: 2,
        title: 'Strength Accumulation',
        weeks: 'Weeks 4–6',
        repScheme: '3–4 × 6–8 @ RPE 8',
        targetE1rmKg: round1(startE + totalSpan * 0.55),
        cue: 'Add +1.25–2.5kg once top-end reps feel crisp.',
      },
      {
        phase: 3,
        title: 'Intensification',
        weeks: 'Weeks 7–9',
        repScheme: '3 × 4–5 @ RPE 8.5',
        targetE1rmKg: round1(startE + totalSpan * 0.85),
        cue: 'Extend rest to 3 min and prioritize top-set weight.',
      },
      {
        phase: 4,
        title: 'Peak & Realization',
        weeks: 'Weeks 10–12',
        repScheme: goal.goalType === 'SETS_REPS' ? `${targetSets}×${targetReps} Attempt` : 'Top 1–3RM Realization',
        targetE1rmKg: round1(targetE1rm),
        cue: `Realize ${targetSummary} fresh after a light taper.`,
      },
    ];

    const repEquivalence = buildRepEquivalenceTable(targetE1rm, isBodyweight, bwKg, step);
    const accessories = getWeakPointAccessories(goal.exerciseName, category, allSets, todayDay);

    // Body weight context advice
    const baselineBw = Number(goal.baselineBodyWeightKg) || 0;
    const bwDeltaSinceStart = baselineBw > 0 ? round1(bwKg - baselineBw) : null;
    let bodyWeightAdvice = `Current BW: ${fmtNum(round1(bwKg))}kg (${fmtNum(currentRelBw)}× BW, ${strengthTier} tier).`;
    if (mode === 'CUT') {
      bodyWeightAdvice += ' In Cut mode, maintaining load while BW drops boosts relative × BW automatically.';
    } else if (mode === 'BULK') {
      bodyWeightAdvice += ' In Bulk mode, a controlled +0.2–0.4 kg/wk surplus fuels steady absolute E1RM jumps.';
    } else {
      bodyWeightAdvice += ' In Maingain mode, steady BW lets every +1.25kg jump raise both absolute and relative strength.';
    }
    if (bwDeltaSinceStart !== null && Math.abs(bwDeltaSinceStart) >= 0.3) {
      bodyWeightAdvice += ` BW change since goal start: ${bwDeltaSinceStart > 0 ? '+' : ''}${fmtNum(bwDeltaSinceStart)}kg.`;
    }

    // Adherence score (0-100)
    let adherenceScore = 60;
    if (achieved) adherenceScore = 100;
    else {
      const freqPts = Math.min(35, Math.round(sessionsPerWeek * 24));
      const progPts = Math.min(40, Math.round((progressPct / 100) * 40));
      const velPts = velocityKgPerWeek > 0 ? Math.min(25, Math.round(12 + velocityKgPerWeek * 10)) : (mode === 'CUT' && retentionPct >= 95 ? 20 : 8);
      adherenceScore = Math.max(15, Math.min(100, freqPts + progPts + velPts));
    }

    const firstSet = nextSessionSets[0] || { weightKg: step, reps: 5 };
    const nextSessionSummary = `${nextSessionSets.length} × ${firstSet.reps} @ ${isBodyweight ? (firstSet.weightKg <= 0 ? 'BW' : `BW+${fmtNum(firstSet.weightKg)}kg`) : `${fmtNum(firstSet.weightKg)}kg`}`;

    return {
      goal,
      mode,
      isBodyweight,
      bodyWeightKg: round1(bwKg),
      baselineBodyWeightKg: baselineBw || null,
      bwDeltaSinceStart,
      baselineE1rmKg: round1(baselineE1rm),
      currentBestE1rmKg: round1(currentBestE1rm),
      currentLatestE1rmKg: round1(currentLatestE1rm),
      allTimeBestE1rmKg: round1(allTimeBestE1rm),
      targetE1rmKg: round1(targetE1rm),
      targetSummary,
      progressPct,
      achieved,
      gapKg,
      gainSinceStartKg,
      currentRelBw,
      targetRelBw,
      retentionPct,
      strengthTier,
      sessionsCount: validSessions.length,
      sessionsSinceCreationCount: sessionsSinceCreation.length,
      sessionsPerWeek,
      daysSinceLastSession,
      velocityKgPerWeek,
      isPlateaued,
      needsFrequency,
      status,
      statusLabel,
      statusColor,
      estimatedWeeksToGoal,
      estimatedTargetDate,
      methodology,
      methodologyRationale,
      nextSessionFocusCue,
      nextSessionSets,
      warmupSets,
      nextSessionSummary,
      nextSets: nextSessionSets.length,
      nextReps: firstSet.reps,
      nextWeight: firstSet.weightKg,
      roadmapPhases,
      repEquivalence,
      accessories,
      bodyWeightAdvice,
      adherenceScore,
      sessions: validSessions,
    };
  }

  function evaluateLiveSession(evaluation, liveSets, bwKg) {
    const valid = (liveSets || []).filter((s) => Number(s.reps) > 0 && (evaluation.isBodyweight || Number(s.weight) > 0));
    const bw = Number(bwKg) > 0 ? Number(bwKg) : evaluation.bodyWeightKg;
    let liveBestE1rm = 0;
    let topSetStr = '—';
    let totalVol = 0;
    for (const s of valid) {
      const w = Number(s.weight) || 0;
      const r = Number(s.reps) || 0;
      const load = evaluation.isBodyweight ? bw + w : w;
      const e = epley(load, r);
      totalVol += w * r;
      if (e > liveBestE1rm) {
        liveBestE1rm = e;
        topSetStr = evaluation.isBodyweight
          ? (w <= 0 ? `BW × ${r}` : `BW+${fmtNum(w)}kg × ${r}`)
          : `${fmtNum(w)}kg × ${r}`;
      }
    }
    liveBestE1rm = round1(liveBestE1rm);
    const updatedProgressPct = evaluation.targetE1rmKg > 0
      ? Math.min(100, Math.round((Math.max(liveBestE1rm, evaluation.currentBestE1rmKg) / evaluation.targetE1rmKg) * 100))
      : evaluation.progressPct;
    const vsRecentDelta = evaluation.currentLatestE1rmKg > 0 && liveBestE1rm > 0
      ? round1(liveBestE1rm - evaluation.currentLatestE1rmKg)
      : null;

    let sessionGrade = '—';
    let headline = 'Log your first working set to start live goal coaching.';
    const bullets = [];
    if (valid.length > 0) {
      if (liveBestE1rm >= evaluation.targetE1rmKg) {
        sessionGrade = 'S+';
        headline = 'Goal target achieved in this session!';
        bullets.push(`Live E1RM ${fmtNum(liveBestE1rm)}kg clears your ${fmtNum(evaluation.targetE1rmKg)}kg target.`);
      } else if (liveBestE1rm > evaluation.currentBestE1rmKg + 0.5) {
        sessionGrade = 'S';
        headline = 'New goal-block personal best in progress!';
        bullets.push(`+${fmtNum(round1(liveBestE1rm - evaluation.currentBestE1rmKg))}kg above your prior block best.`);
      } else if (evaluation.mode === 'CUT' && evaluation.allTimeBestE1rmKg > 0 && liveBestE1rm >= evaluation.allTimeBestE1rmKg * 0.95) {
        sessionGrade = 'A+';
        headline = 'Strong cut retention (≥95% of peak).';
        bullets.push(`Holding ${Math.round((liveBestE1rm / evaluation.allTimeBestE1rmKg) * 100)}% of peak E1RM.`);
      } else if (vsRecentDelta !== null && vsRecentDelta >= -0.5) {
        sessionGrade = 'A';
        headline = 'Solid working session matching recent strength.';
        bullets.push(`On pace with recent baseline (${fmtNum(evaluation.currentLatestE1rmKg)}kg E1RM).`);
      } else {
        sessionGrade = 'B';
        headline = 'Building working volume — focus on clean reps.';
        bullets.push(`Currently ${fmtNum(round1(evaluation.targetE1rmKg - liveBestE1rm))}kg away from goal E1RM.`);
      }
    }

    const nextIdx = valid.length;
    const nextPrescribed = evaluation.nextSessionSets[nextIdx] || evaluation.nextSessionSets[evaluation.nextSessionSets.length - 1];
    const nextSetCallout = nextPrescribed
      ? `Next set (#${nextIdx + 1}): ${nextPrescribed.reps} reps @ ${evaluation.isBodyweight && nextPrescribed.weightKg <= 0 ? 'BW' : `${fmtNum(nextPrescribed.weightKg)}kg`} (${nextPrescribed.role}, RPE ${nextPrescribed.rpe})`
      : 'All prescribed sets completed — wrap up cleanly.';

    return {
      validSetsCount: valid.length,
      liveBestE1rmKg: liveBestE1rm,
      topSetStr,
      totalVolKg: round1(totalVol),
      updatedProgressPct,
      vsRecentDelta,
      sessionGrade,
      headline,
      bullets,
      nextSetCallout,
    };
  }

  function generateExerciseReport(evaluation) {
    const keyStrengths = [];
    const bottlenecksAndFixes = [];

    if (evaluation.gainSinceStartKg > 0) {
      keyStrengths.push(`Gained +${fmtNum(evaluation.gainSinceStartKg)}kg E1RM since starting this goal.`);
    }
    if (evaluation.sessionsPerWeek >= 1.0) {
      keyStrengths.push(`Consistent training frequency at ${fmtNum(evaluation.sessionsPerWeek)} sessions/week.`);
    }
    if (evaluation.mode === 'CUT' && evaluation.retentionPct >= 95) {
      keyStrengths.push(`Excellent Cut retention: holding ${Math.round(evaluation.retentionPct)}% of peak E1RM.`);
    }
    if (!keyStrengths.length) {
      keyStrengths.push(`Baseline established at ${fmtNum(evaluation.currentBestE1rmKg)}kg E1RM (${evaluation.strengthTier} tier).`);
    }

    if (evaluation.isPlateaued) {
      bottlenecksAndFixes.push('Recent E1RM has plateaued — switch to the DUP Plateau-Breaker wave for 2–3 weeks.');
    }
    if (evaluation.needsFrequency) {
      bottlenecksAndFixes.push('Low training frequency (< 1 session per 2 weeks) — schedule this lift at least once weekly.');
    }
    const missingAcc = evaluation.accessories.filter((a) => a.status === 'Missing');
    if (missingAcc.length) {
      bottlenecksAndFixes.push(`Add high-transfer accessory work: ${missingAcc.slice(0, 2).map((a) => a.name).join(' & ')}.`);
    }
    if (!bottlenecksAndFixes.length) {
      bottlenecksAndFixes.push(`Stay on ${evaluation.methodology} and push Set 1 by +1 rep or +${evaluation.isBodyweight ? '1.25' : '2.5'}kg when crisp.`);
    }

    const volumeTrendSummary = `${evaluation.sessionsCount} total sessions logged · ${fmtNum(evaluation.sessionsPerWeek)}/wk over the last 4 weeks.`;
    const sessionHistory = [...evaluation.sessions].reverse().map((s, idx, arr) => {
      const prev = arr[idx + 1];
      const delta = prev && prev.e1rm && s.e1rm ? round1(s.e1rm - prev.e1rm) : null;
      const topSet = s.best
        ? `${evaluation.isBodyweight && (s.best.weight || 0) <= 0 ? 'BW' : `${fmtNum(s.best.weight)}kg`} × ${s.best.reps}`
        : '—';
      let note = 'Solid working session';
      if (s.e1rm >= evaluation.targetE1rmKg) note = 'Goal target reached';
      else if (s.isE1rmPr) note = 'All-time E1RM PR';
      else if (delta !== null && delta > 0.5) note = `+${fmtNum(delta)}kg vs prior`;
      else if (delta !== null && delta < -0.5) note = evaluation.mode === 'CUT' ? 'Minor deficit fluctuation' : `${fmtNum(delta)}kg dip`;
      return {
        date: s.date,
        e1rmKg: s.e1rm,
        deltaKg: delta,
        topSet,
        isMilestone: s.isE1rmPr || s.e1rm >= evaluation.targetE1rmKg,
        coachNote: note,
      };
    });

    return {
      evaluation,
      keyStrengths,
      bottlenecksAndFixes,
      volumeTrendSummary,
      bodyWeightImpactSummary: evaluation.bodyWeightAdvice,
      sessionHistory,
    };
  }

  function generateAllGoalsReport(evaluations, trainingMode, bwKg) {
    const active = (evaluations || []).filter((e) => e.goal.enabled !== false);
    const total = active.length;
    const achievedCount = active.filter((e) => e.achieved).length;
    const onTrackCount = active.filter((e) => e.achieved || ['ON_TRACK', 'AHEAD', 'CUT_HOLDING'].includes(e.status)).length;
    const needsFocusCount = active.filter((e) => ['PLATEAU_ALERT', 'NEEDS_FREQUENCY', 'CUT_WATCH'].includes(e.status)).length;
    const avgProgressPct = total ? Math.round(active.reduce((a, e) => a + e.progressPct, 0) / total) : 0;
    const avgAdherence = total ? Math.round(active.reduce((a, e) => a + e.adherenceScore, 0) / total) : 0;

    const summaryBullets = [];
    summaryBullets.push(`Active phase: ${trainingMode} · Body weight: ${fmtNum(round1(bwKg))}kg · Portfolio completion: ${avgProgressPct}% across ${total} active goal${total === 1 ? '' : 's'}.`);
    const strongestRel = [...active].sort((a, b) => b.currentRelBw - a.currentRelBw)[0];
    if (strongestRel && strongestRel.currentRelBw > 0) {
      summaryBullets.push(`Strongest relative lift: ${strongestRel.goal.exerciseName} at ${fmtNum(strongestRel.currentRelBw)}× BW (${strongestRel.strengthTier}).`);
    }
    const closest = active.filter((e) => !e.achieved).sort((a, b) => b.progressPct - a.progressPct)[0];
    if (closest) {
      summaryBullets.push(`Closest breakthrough: ${closest.goal.exerciseName} (${closest.progressPct}% — ${fmtNum(closest.gapKg)}kg to go).`);
    }
    const plateaued = active.filter((e) => e.isPlateaued);
    if (plateaued.length) {
      summaryBullets.push(`Plateau action needed on ${plateaued.map((e) => e.goal.exerciseName).join(', ')} — apply wave loading.`);
    }
    const lowFreq = active.filter((e) => e.needsFrequency);
    if (lowFreq.length) {
      summaryBullets.push(`Frequency alert: ${lowFreq.map((e) => e.goal.exerciseName).join(', ')} not trained recently.`);
    }

    return {
      total,
      achievedCount,
      onTrackCount,
      needsFocusCount,
      avgProgressPct,
      avgAdherence,
      bodyWeightKg: round1(bwKg),
      trainingMode,
      summaryBullets,
      evaluations: active,
    };
  }

  return {
    epley,
    weightForReps,
    classifyStrengthTier,
    buildRepEquivalenceTable,
    getWeakPointAccessories,
    evaluateGoal,
    evaluateLiveSession,
    generateExerciseReport,
    generateAllGoalsReport,
  };
}));
