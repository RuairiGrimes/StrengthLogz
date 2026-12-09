const test = require('node:test');
const assert = require('node:assert');
const GoalEngine = require('../src/goal-engine');
const TrainingMode = require('../src/training-mode');

test('GoalEngine evaluates E1RM, SETS_REPS, live session, exercise report, and master report', () => {
  const sessions = [
    { date: '01-NOV-2026', e1rm: 100, top: 85, best: { weight: 85, reps: 5 }, sets: [{ weight: 85, reps: 5 }], isE1rmPr: true },
    { date: '08-NOV-2026', e1rm: 102.5, top: 87.5, best: { weight: 87.5, reps: 5 }, sets: [{ weight: 87.5, reps: 5 }], isE1rmPr: true },
    { date: '15-NOV-2026', e1rm: 105, top: 90, best: { weight: 90, reps: 5 }, sets: [{ weight: 90, reps: 5 }], isE1rmPr: true },
  ];
  const goal = {
    id: 'g-bench',
    exerciseName: 'Bench Press',
    goalType: 'E1RM',
    targetE1rmKg: 120,
    baselineE1rmKg: 100,
    baselineBodyWeightKg: 80,
    createdDate: '01-NOV-2026',
    enabled: true,
  };

  const ev = GoalEngine.evaluateGoal({
    goal,
    sessions,
    allSets: [],
    category: 'Chest',
    isBodyweight: false,
    bodyWeightKg: 80,
    trainingMode: 'BULK',
    todayIso: '2026-11-17',
  });

  assert.strictEqual(ev.currentBestE1rmKg, 105);
  assert.strictEqual(ev.targetE1rmKg, 120);
  assert.strictEqual(ev.achieved, false);
  assert.ok(ev.nextSessionSets.length >= 3);
  assert.strictEqual(ev.warmupSets.length, 3);
  assert.strictEqual(ev.roadmapPhases.length, 4);
  assert.strictEqual(ev.repEquivalence.length, 6);
  assert.strictEqual(ev.accessories.length, 3);

  const live = GoalEngine.evaluateLiveSession(ev, [{ weight: 92.5, reps: 6 }], 80);
  assert.ok(live.liveBestE1rmKg > 105);
  assert.strictEqual(live.sessionGrade, 'S');

  const report = GoalEngine.generateExerciseReport(ev);
  assert.strictEqual(report.sessionHistory.length, 3);
  assert.ok(report.keyStrengths.length >= 1);

  const master = GoalEngine.generateAllGoalsReport([ev], 'Bulk', 80);
  assert.strictEqual(master.total, 1);
  assert.ok(master.summaryBullets.length >= 1);
});

test('TrainingMode isExpectedCutDip handles Cut and tiny Maingain dips', () => {
  assert.strictEqual(TrainingMode.isExpectedCutDip('CUT', 96, 100), true);
  assert.strictEqual(TrainingMode.isExpectedCutDip('CUT', 90, 100), false);
  assert.strictEqual(TrainingMode.isExpectedCutDip('MAINGAIN', 99, 100), true);
  assert.strictEqual(TrainingMode.isExpectedCutDip('MAINGAIN', 96, 100), false);
  assert.strictEqual(TrainingMode.isExpectedCutDip('BULK', 99, 100), false);
});
