import { useState } from 'react'

type Progress = { minutes: number; streak: number; completed: number }
type ScreenProps = { progress: Progress }

const units = [
  { number: '01', category: 'Fidel', title: 'Meet the Fidel', description: 'Get comfortable with the seven vowel orders and your first letter families.', glyph: 'ሀ', time: '12 min', progress: 42, label: 'IN PROGRESS', color: 'green' },
  { number: '02', category: 'Vocabulary', title: 'A warm hello', description: 'Learn greetings and the words to begin a conversation.', glyph: 'ሰ', time: '18 min', progress: 0, label: 'UP NEXT', color: 'gold' },
  { number: '03', category: 'Reading', title: 'Read your first words', description: 'Blend familiar Fidel letters into short everyday words.', glyph: 'ኣ', time: '20 min', progress: 0, label: 'UP NEXT', color: 'peach' },
  { number: '04', category: 'Listening', title: 'Listen for meaning', description: 'Build confidence by noticing sounds and familiar phrases.', glyph: '◖', time: '16 min', progress: 0, label: 'UP NEXT', color: 'blue' },
  { number: '05', category: 'Speaking', title: 'Say it your way', description: 'Practice useful phrases at a comfortable, unhurried pace.', glyph: 'ም', time: '22 min', progress: 0, label: 'UP NEXT', color: 'lilac' },
  { number: '06', category: 'Writing', title: 'Make it yours', description: 'Trace and write your first Fidel characters.', glyph: '✎', time: '18 min', progress: 0, label: 'UP NEXT', color: 'mint' },
]

const phrases = [
  { fidel: 'ሰላም', latin: 'selam', meaning: 'Hello · peace', context: 'A friendly way to greet someone.', speech: 'Selam' },
  { fidel: 'ማይ', latin: 'may', meaning: 'Water', context: 'A useful everyday word.', speech: 'May' },
  { fidel: 'ቤት', latin: 'bet', meaning: 'House · home', context: 'A familiar word to practice reading.', speech: 'Bet' },
]

function ScreenHeading({ eyebrow, title, children }: { eyebrow: string; title: string; children?: React.ReactNode }) {
  return <div className="screen-heading"><div><p className="eyebrow">{eyebrow}</p><h1>{title}</h1></div>{children}</div>
}

function PreviewNote({ children = 'Interactive preview · sample content only' }: { children?: string }) {
  return <div className="preview-note"><span className="preview-note-dot" />{children}</div>
}

export function LearnScreen({ onOpenLesson }: ScreenProps & { onOpenLesson: (title: string) => void }) {
  const [filter, setFilter] = useState('All')
  const filters = ['All', 'Fidel', 'Vocabulary', 'Reading', 'Listening', 'Speaking', 'Writing']
  const visible = filter === 'All' ? units : units.filter((unit) => unit.category === filter)
  return <div className="subscreen">
    <ScreenHeading eyebrow="YOUR LEARNING PATH" title="Learn at your own rhythm."><PreviewNote /></ScreenHeading>
    <p className="screen-subtitle">A clear path, one little lesson at a time. Choose a unit that feels right for today.</p>
    <div className="learn-summary"><div><span className="summary-icon">◷</span><span><small>DAILY GOAL</small><strong>15 minutes</strong></span></div><div><span className="summary-icon gold-summary">✳</span><span><small>COURSE SHAPE</small><strong>6 gentle units</strong></span></div><div><span className="summary-icon peach-summary">♡</span><span><small>YOUR PACE</small><strong>No rush, ever</strong></span></div></div>
    <div className="filter-row" role="group" aria-label="Filter lessons by skill">{filters.map((item) => <button key={item} className={`filter-chip ${filter === item ? 'selected' : ''}`} onClick={() => setFilter(item)}>{item}</button>)}</div>
    <div className="unit-grid">{visible.map((unit) => <button key={unit.number} className="unit-card" onClick={() => onOpenLesson(unit.title)}><div className="unit-card-top"><span className={`unit-glyph ${unit.color}`}>{unit.glyph}</span><span className={`unit-label ${unit.progress > 0 ? 'in-progress' : ''}`}>{unit.label}</span></div><span className="unit-number">UNIT {unit.number} <i /> {unit.category.toUpperCase()}</span><strong>{unit.title}</strong><p>{unit.description}</p><div className="unit-footer"><span>◷ &nbsp;{unit.time}</span><span>{unit.progress > 0 ? `${unit.progress}% complete` : '5 short lessons'}</span></div><div className="unit-progress"><span><i style={{ width: `${unit.progress}%` }} /></span></div></button>)}</div>
    <div className="gentle-reminder"><span>✦</span><div><strong>Little and often is a lovely way to learn.</strong><p>Each unit is designed to feel manageable. Come back whenever you're ready.</p></div></div>
  </div>
}

export function PracticeScreen({ onOpenLesson, onStartQuiz, onStartFlashcards }: ScreenProps & { onOpenLesson: (title: string) => void; onStartQuiz: () => void; onStartFlashcards: () => void }) {
  return <div className="subscreen">
    <ScreenHeading eyebrow="A LITTLE PRACTICE" title="Make it stick."><PreviewNote /></ScreenHeading>
    <p className="screen-subtitle">Come back to familiar sounds and words. A few small repetitions can go a long way.</p>
    <section className="challenge-card"><div className="challenge-decoration">✳</div><div className="challenge-copy"><span className="pill-label"><span className="pulse" /> TODAY'S GENTLE CHALLENGE</span><h2>One greeting, three little steps.</h2><p>Recognize it, read it, then say it aloud if you’d like.</p><button className="primary-button" onClick={onStartQuiz}>Begin the 1-minute practice <span>→</span></button></div><div className="challenge-glyph">ሰላም</div></section>
    <div className="section-heading practice-heading"><div><p className="eyebrow">CHOOSE A PRACTICE</p><h2>How would you like to learn?</h2></div></div>
    <div className="practice-grid">
      <button className="practice-mode" onClick={onStartQuiz}><span className="practice-mode-icon mode-quiz">✓</span><span className="mode-tag">QUICK CHECK</span><strong>Mini quiz</strong><p>Choose the meaning that matches a familiar word.</p><span className="mode-link">About 1 min <b>→</b></span></button>
      <button className="practice-mode" onClick={onStartFlashcards}><span className="practice-mode-icon mode-cards">▤</span><span className="mode-tag">WORD REVIEW</span><strong>Flashcards</strong><p>Turn a card over to reveal a meaning and a small hint.</p><span className="mode-link">3 sample cards <b>→</b></span></button>
      <button className="practice-mode" onClick={() => onOpenLesson('Fidel letter review')}><span className="practice-mode-icon mode-letters">ሀ</span><span className="mode-tag">LOOK & RECOGNIZE</span><strong>Letter family</strong><p>Explore the shapes in one Fidel family, side by side.</p><span className="mode-link">7 vowel orders <b>→</b></span></button>
    </div>
    <section className="review-panel"><div className="review-panel-symbol">ሰ</div><div><span className="eyebrow">A WORD TO KEEP CLOSE</span><strong>ሰላም <i>·</i> selam</strong><p>Hello · peace</p></div><button className="text-button" onClick={onStartFlashcards}>Review word <span>→</span></button></section>
  </div>
}

export function SpeakScreen({ onPlay }: ScreenProps & { onPlay: (text: string) => void }) {
  return <div className="subscreen">
    <ScreenHeading eyebrow="LISTEN & SPEAK" title="Words made for everyday."><PreviewNote /></ScreenHeading>
    <p className="screen-subtitle">Explore a few beginner-friendly words and phrases. The sound button uses synthetic speech from your browser when available.</p>
    <section className="speak-hero"><div><span className="pill-label"><span className="pulse" /> PHRASE OF THE DAY</span><div className="speak-hero-word" lang="ti">ሰላም</div><p><i>selam</i> <span>·</span> Hello · peace</p></div><button className="listen-large" onClick={() => onPlay('Selam')}><span>▶</span> Play preview</button><div className="speak-hero-deco">ሰ</div></section>
    <div className="section-heading phrase-heading"><div><p className="eyebrow">A TINY STARTER LIBRARY</p><h2>Words for your first conversations</h2></div><span className="library-count">03 PHRASES</span></div>
    <div className="phrase-library">{phrases.map((phrase, index) => <article className="phrase-card" key={phrase.fidel}><span className="phrase-index">0{index + 1}</span><div className="phrase-card-main"><span className="phrase-kind">{index === 0 ? 'GREETING' : 'EVERYDAY WORD'}</span><div className="phrase-script" lang="ti">{phrase.fidel}</div><span className="phrase-latin">{phrase.latin}</span></div><div className="phrase-card-meaning"><strong>{phrase.meaning}</strong><span>{phrase.context}</span></div><button className="audio-button" aria-label={`Play synthetic preview for ${phrase.latin}`} onClick={() => onPlay(phrase.speech)}>▶</button></article>)}</div>
    <div className="audio-integrity"><span>ⓘ</span><p><strong>A note about audio</strong><br />These previews are device-generated synthetic speech, not native-speaker recordings. Tigrinya pronunciation can vary by region and speaker.</p></div>
  </div>
}

export function ProgressScreen({ progress }: ScreenProps) {
  const [period, setPeriod] = useState('This week')
  const values = period === 'This week' ? [2, 4, 3, 6, 2, 5, Math.max(1, progress.minutes / 2)] : [3, 2, 4, 5, 3, 4, 6, 2, 4, 7, 3, Math.max(1, progress.minutes / 2)]
  const labels = period === 'This week' ? ['M', 'T', 'W', 'T', 'F', 'S', 'S'] : ['1', '2', '3', '4', '5', '6', '7', '8', '9', '10', '11', '12']
  return <div className="subscreen">
    <ScreenHeading eyebrow="YOUR GROWING HABIT" title="Progress, at your own pace."><PreviewNote>Local preview stats · saved on this device</PreviewNote></ScreenHeading>
    <p className="screen-subtitle">A small look at the time you’ve spent with Tigrinya. Every minute counts.</p>
    <div className="stat-grid"><div className="stat-card"><span className="stat-icon stat-green">◷</span><small>TODAY</small><strong>{progress.minutes}<i> min</i></strong><span>of a 15 min daily goal</span></div><div className="stat-card"><span className="stat-icon stat-gold">✦</span><small>CURRENT STREAK</small><strong>{progress.streak}<i> days</i></strong><span>One day at a time</span></div><div className="stat-card"><span className="stat-icon stat-peach">✓</span><small>LESSONS FINISHED</small><strong>{progress.completed}<i> lessons</i></strong><span>Every step matters</span></div><div className="stat-card"><span className="stat-icon stat-blue">♡</span><small>TIME WITH TIGRINYA</small><strong>{Math.max(progress.minutes, 24)}<i> min</i></strong><span>A lovely start</span></div></div>
    <section className="activity-panel"><div className="activity-top"><div><p className="eyebrow">YOUR PRACTICE RHYTHM</p><h2>Showing {period.toLowerCase()}</h2></div><div className="period-toggle" role="group" aria-label="Choose activity period"><button className={period === 'This week' ? 'selected' : ''} onClick={() => setPeriod('This week')}>Week</button><button className={period === 'This month' ? 'selected' : ''} onClick={() => setPeriod('This month')}>Month</button></div></div><div className={`activity-chart ${period === 'This month' ? 'month-chart' : ''}`} aria-label="Sample practice minutes per day">{values.map((value, index) => <div className="chart-column" key={`${labels[index]}-${index}`}><div className="bar-track"><span style={{ height: `${Math.min(100, value / 8 * 100)}%` }} /></div><small>{labels[index]}</small></div>)}</div><div className="chart-caption"><span><i /> Practice minutes</span><small>Illustrative activity · this is a UI preview</small></div></section>
    <div className="progress-bottom-grid"><section className="milestone-panel"><p className="eyebrow">MILESTONES</p><h2>Good things take practice.</h2><div className="milestone-row"><span className="milestone-badge">✧</span><div><strong>First steps</strong><small>Begin with one lesson</small></div><span className="milestone-state">IN PROGRESS</span></div><div className="milestone-row"><span className="milestone-badge milestone-muted">✦</span><div><strong>Five-day rhythm</strong><small>Return to learning five days</small></div><span className="milestone-lock">—</span></div></section><section className="consistency-card"><span className="consistency-flower">✿</span><p className="eyebrow">A KIND REMINDER</p><h2>Consistency is not perfection.</h2><p>Your sample progress stays in this browser. It’s here to show how a learning history could feel—no account or server is connected.</p></section></div>
  </div>
}
