import { useEffect, useState } from 'react'
import './App.css'
import { LearnScreen, PracticeScreen, ProgressScreen, SpeakScreen } from './ExploreScreens'

type ModalKind = 'lesson' | 'quiz' | 'speak' | 'flashcard' | null

type Screen = 'Today' | 'Learn' | 'Practice' | 'Speak' | 'Progress'

type Progress = {
  minutes: number
  streak: number
  completed: number
}

const starterProgress: Progress = { minutes: 8, streak: 3, completed: 2 }
const letters = [
  { fidel: 'ሀ', sound: 'ha', order: 'First order' },
  { fidel: 'ሁ', sound: 'hu', order: 'Second order' },
  { fidel: 'ሂ', sound: 'hi', order: 'Third order' },
  { fidel: 'ሃ', sound: 'ha', order: 'Fourth order' },
  { fidel: 'ሄ', sound: 'he', order: 'Fifth order' },
  { fidel: 'ህ', sound: 'h', order: 'Sixth order' },
  { fidel: 'ሆ', sound: 'ho', order: 'Seventh order' },
]
const navigation = [
  { label: 'Today', icon: '◷', target: 'today' },
  { label: 'Learn', icon: '▤', target: 'learn' },
  { label: 'Practice', icon: '✳', target: 'practice' },
  { label: 'Speak', icon: '◖', target: 'speak' },
  { label: 'Progress', icon: '▥', target: 'progress' },
]

function readProgress(): Progress {
  try {
    const value = localStorage.getItem('fidelna-web-progress')
    if (value) return { ...starterProgress, ...JSON.parse(value) as Partial<Progress> }
  } catch {
    // Keep the learning demo usable when storage is disabled.
  }
  return starterProgress
}

function App() {
  const [progress, setProgress] = useState<Progress>(readProgress)
  const [modal, setModal] = useState<ModalKind>(null)
  const [activeNav, setActiveNav] = useState<Screen>('Today')
  const [selectedAnswer, setSelectedAnswer] = useState<string | null>(null)
  const [letterIndex, setLetterIndex] = useState(0)
  const [notice, setNotice] = useState('')
  const [flashcardFlipped, setFlashcardFlipped] = useState(false)
  const [flashcardIndex, setFlashcardIndex] = useState(0)
  const [lessonTitle, setLessonTitle] = useState('Meet the first letters')

  useEffect(() => {
    try {
      localStorage.setItem('fidelna-web-progress', JSON.stringify(progress))
    } catch {
      // Progress remains available for this session if storage is unavailable.
    }
  }, [progress])

  useEffect(() => {
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }, [activeNav])

  useEffect(() => {
    if (!modal) return
    const closeOnEscape = (event: KeyboardEvent) => {
      if (event.key === 'Escape') setModal(null)
    }
    window.addEventListener('keydown', closeOnEscape)
    return () => window.removeEventListener('keydown', closeOnEscape)
  }, [modal])

  const goTo = (_target: string, label: string) => {
    setActiveNav(label as Screen)
    setModal(null)
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  const finishLesson = () => {
    setProgress((current) => ({ ...current, minutes: Math.min(15, current.minutes + 3), completed: current.completed + 1 }))
    setNotice('Lovely work — your practice has been saved.')
    setModal(null)
    window.setTimeout(() => setNotice(''), 3500)
  }

  const speakGreeting = () => playPreview('Selam')

  const quizCorrect = selectedAnswer === 'ሰላም'
  const playPreview = (text: string) => {
    if (typeof window.speechSynthesis === 'undefined') {
      setNotice('Synthetic speech is not available in this browser.')
      window.setTimeout(() => setNotice(''), 3500)
      return
    }
    window.speechSynthesis.cancel()
    const utterance = new SpeechSynthesisUtterance(text)
    utterance.lang = 'ti-ET'
    window.speechSynthesis.speak(utterance)
  }

  const openLesson = (title = 'Meet the first letters') => {
    setLessonTitle(title)
    setLetterIndex(0)
    setModal('lesson')
  }

  return (
    <div className="app-shell" id="today">
      <aside className="sidebar" aria-label="Main navigation">
        <a className="brand" href="#today" onClick={() => setActiveNav('Today')} aria-label="Fidelna home">
          <span className="brand-mark">ፊ</span>
          <span className="brand-name">fidelna<span>.</span><small>YOUR TIGRINYA JOURNEY</small></span>
        </a>
        <div className="side-label">YOUR SPACE</div>
        <nav className="main-nav">
          {navigation.map((item) => (
            <button key={item.label} className={`nav-link ${activeNav === item.label ? 'active' : ''}`} onClick={() => goTo(item.target, item.label)}>
              <span className="nav-icon" aria-hidden="true">{item.icon}</span>{item.label}
              {item.label === 'Practice' && <span className="nav-dot" />}
            </button>
          ))}
        </nav>
        <div className="sidebar-bottom">
          <div className="streak-card"><span className="flame">✦</span><div><strong>{progress.streak} day streak</strong><small>You're building a rhythm</small></div></div>
          <div className="profile"><div className="avatar">M</div><div><strong>My learning space</strong><small>Beginner · Tigrinya</small></div><span className="profile-more">···</span></div>
        </div>
      </aside>

      <main className="main-area">
        <header className="topbar">
          <div className="breadcrumb"><span>My learning space</span><b>/</b><strong>{activeNav}</strong></div>
          <div className="top-actions"><span className="today-date"><i className="preview-status-dot" /> Interactive preview · local only</span><button className="help-button" aria-label="About Fidelna" onClick={() => { setNotice('Fidelna is a gentle, beginner-friendly way to learn Tigrinya.'); window.setTimeout(() => setNotice(''), 3500) }}>?</button></div>
        </header>

        <div className="content-wrap">
          {activeNav === 'Today' ? <>
          <section className="welcome-row">
            <div><p className="eyebrow">SUNDAY, DECEMBER 13 <span className="sun">✳</span></p><h1>Small steps, <em>strong roots.</em></h1><p className="welcome-copy">Every letter brings you closer to the language. Ready for today's little lesson?</p></div>
            <div className="avatar-large" aria-hidden="true">ሰ</div>
          </section>

          <section className="daily-card" aria-labelledby="daily-title">
            <div className="daily-copy"><span className="pill-label"><span className="pulse" /> YOUR DAILY RHYTHM</span><h2 id="daily-title">A little Tigrinya goes a long way.</h2><p>You’ve made <strong>{progress.minutes} of 15 minutes</strong> today. Keep your streak blooming.</p><button className="primary-button" onClick={() => openLesson()}>Continue learning <span aria-hidden="true">→</span></button></div>
            <div className="progress-art" aria-label={`${progress.minutes} of 15 minutes practiced`}>
              <div className="progress-ring" style={{ '--progress': `${Math.min(100, progress.minutes / 15 * 100)}%` } as React.CSSProperties}><div className="ring-inner"><strong>{progress.minutes}<small>min</small></strong><span>of 15</span></div></div>
              <span className="ring-spark spark-one">✦</span><span className="ring-spark spark-two">✧</span>
            </div>
            <div className="card-decoration deco-one">ሀ</div><div className="card-decoration deco-two">ፊ</div>
          </section>

          <section className="section-block" id="learn">
            <div className="section-heading"><div><p className="eyebrow">YOUR LEARNING PATH</p><h2>Pick up where you left off</h2></div><button className="text-button" onClick={() => setActiveNav('Learn')}>View all lessons <span>→</span></button></div>
            <div className="lesson-grid">
              <button className="lesson-card current-lesson" onClick={() => openLesson()}>
                <div className="lesson-top"><span className="lesson-icon alphabet-icon">ሀ</span><span className="lesson-status">IN PROGRESS</span></div><span className="lesson-kicker">UNIT 01 · THE FIDEL</span><strong>Meet the first letters</strong><span className="lesson-description">Start with the sounds of ሀ and ለ.</span><div className="lesson-progress"><span><i style={{ width: '42%' }} /></span><small>2 of 5</small></div>
              </button>
              <button className="lesson-card" onClick={() => { setActiveNav('Learn'); openLesson() }}>
                <div className="lesson-top"><span className="lesson-icon words-icon">ሰ</span><span className="lesson-arrow">↗</span></div><span className="lesson-kicker">UNIT 02 · FIRST WORDS</span><strong>A warm hello</strong><span className="lesson-description">Say selam and meet a useful greeting.</span><div className="lesson-footer"><span>◷ &nbsp;4 min</span><span className="locked-label">UP NEXT</span></div>
              </button>
              <button className="lesson-card" onClick={() => { setActiveNav('Learn'); openLesson() }}>
                <div className="lesson-top"><span className="lesson-icon book-icon">Aa</span><span className="lesson-arrow">↗</span></div><span className="lesson-kicker">UNIT 03 · READING</span><strong>Read your first word</strong><span className="lesson-description">Bring the letters together, one sound at a time.</span><div className="lesson-footer"><span>◷ &nbsp;6 min</span><span className="locked-label">COMING SOON</span></div>
              </button>
            </div>
          </section>

          <section className="lower-grid">
            <div className="section-block alphabet-section" id="practice">
              <div className="section-heading compact"><div><p className="eyebrow">A QUICK LOOK</p><h2>Fidel family of the day</h2></div><button className="round-arrow" aria-label="Practice the alphabet" onClick={() => { setSelectedAnswer(null); setModal('quiz') }}>→</button></div>
              <p className="alphabet-intro">One sound, seven vowel orders. Tap a letter to explore.</p>
              <div className="letter-row">{letters.map((letter, index) => <button key={letter.fidel} className={`letter-tile ${letterIndex === index ? 'selected' : ''}`} onClick={() => setLetterIndex(index)} aria-label={`${letter.fidel}, ${letter.sound}, ${letter.order}`}><strong>{letter.fidel}</strong><span>{letter.sound}</span></button>)}</div>
              <div className="letter-detail"><span className="detail-glyph">{letters[letterIndex].fidel}</span><div><strong>{letters[letterIndex].sound} · {letters[letterIndex].order.toLowerCase()}</strong><p>Listen, look, and say it out loud. The vowel changes; the letter family stays.</p></div><button className="audio-button" aria-label="Hear a synthetic pronunciation" onClick={() => playPreview(letters[letterIndex].sound)}>▶</button></div>
            </div>
            <div className="section-block speak-card" id="speak">
              <div className="section-heading compact"><div><p className="eyebrow">SAY IT WITH CARE</p><h2>Today's useful phrase</h2></div><span className="phrase-spark">✧</span></div>
              <div className="phrase-display"><strong lang="ti">ሰላም</strong><span>selam</span></div><p className="phrase-meaning">Hello · peace</p><div className="phrase-actions"><button className="listen-button" onClick={speakGreeting}>▶ &nbsp; Listen to synthetic audio</button><button className="learn-phrase" onClick={() => setModal('speak')}>Phrase notes <span>→</span></button></div><p className="audio-note">Synthetic voice preview · not a native-speaker recording</p>
            </div>
          </section>

          <section className="progress-strip" id="progress"><div className="strip-symbol">✳</div><div className="strip-copy"><strong>You're growing a lovely habit.</strong><span>{progress.completed} lessons completed · {progress.streak} day streak · {progress.minutes} min practiced today</span></div><button className="text-button" onClick={() => setActiveNav('Progress')}>Your progress <span>→</span></button></section>
          </> : activeNav === 'Learn' ? <LearnScreen progress={progress} onOpenLesson={openLesson} />
            : activeNav === 'Practice' ? <PracticeScreen progress={progress} onOpenLesson={openLesson} onStartQuiz={() => { setSelectedAnswer(null); setModal('quiz') }} onStartFlashcards={() => { setFlashcardFlipped(false); setFlashcardIndex(0); setModal('flashcard') }} />
              : activeNav === 'Speak' ? <SpeakScreen progress={progress} onPlay={playPreview} />
                : <ProgressScreen progress={progress} />}
          <footer className="footer"><span>Made with care for your Tigrinya journey.</span><span>Fidelna <b>·</b> Learn at your own rhythm</span></footer>
        </div>
      </main>

      {notice && <div className="toast" role="status">{notice}</div>}

      {modal && <div className="modal-backdrop" onMouseDown={(event) => { if (event.target === event.currentTarget) setModal(null) }}>
        <section className="learning-modal" role="dialog" aria-modal="true" aria-labelledby="modal-title">
          <button className="modal-close" onClick={() => setModal(null)} aria-label="Close">×</button>
          {modal === 'lesson' && <><span className="eyebrow">UNIT 01 · THE FIDEL</span><div className="modal-letter">{letters[letterIndex].fidel}</div><h2 id="modal-title">{lessonTitle === 'Meet the first letters' ? `Meet the ${letters[letterIndex].sound} sound` : lessonTitle}</h2><p className="modal-copy">{lessonTitle === 'Meet the first letters' ? <>This is the {letters[letterIndex].order.toLowerCase()} of the ሀ family. Say it gently: <strong>{letters[letterIndex].sound}</strong>. Tigrinya letters change shape with their vowel order.</> : <>This sample lesson uses a Fidel activity to demonstrate the learning flow. Full lesson content can be added when the course is ready.</>}</p><div className="modal-tip"><span>✦</span><p>Look at the small change in shape as you move across the family. Take your time—recognition comes with repetition.</p></div><div className="modal-actions"><button className="secondary-button" onClick={() => setLetterIndex((letterIndex + letters.length - 1) % letters.length)}>← Previous</button><button className="primary-button" onClick={() => letterIndex < letters.length - 1 ? setLetterIndex(letterIndex + 1) : finishLesson()}>{letterIndex < letters.length - 1 ? 'Next letter →' : 'Finish lesson ✓'}</button></div></>}
          {modal === 'quiz' && <><span className="eyebrow">QUICK PRACTICE · 1 QUESTION</span><div className="quiz-symbol">ሰ</div><h2 id="modal-title">Which word means “hello”?</h2><p className="modal-copy">Choose the Tigrinya greeting you learned today.</p><div className="answer-list">{[{ value: 'ሰላም', label: 'selam' }, { value: 'ማይ', label: 'may' }, { value: 'ቤት', label: 'bet' }].map((answer) => <button key={answer.value} className={`answer-option ${selectedAnswer === answer.value ? 'chosen' : ''} ${selectedAnswer && answer.value === 'ሰላም' ? 'correct' : ''}`} onClick={() => setSelectedAnswer(answer.value)}><span lang="ti">{answer.value}</span><small>{answer.label}</small><span className="answer-check">{selectedAnswer && answer.value === 'ሰላም' ? '✓' : ''}</span></button>)}</div>{selectedAnswer && <div className={`answer-feedback ${quizCorrect ? 'is-correct' : ''}`} role="status">{quizCorrect ? 'That’s right — ሰላም (selam) means hello or peace.' : 'Not quite. ሰላም (selam) is the greeting. Give it another try.'}</div>}<div className="modal-actions"><button className="secondary-button" onClick={() => setModal(null)}>Maybe later</button><button className="primary-button" disabled={!quizCorrect} onClick={finishLesson}>Save practice ✓</button></div></>}
          {modal === 'flashcard' && <><span className="eyebrow">WORD REVIEW · SAMPLE DECK</span><div className={`flashcard-face ${flashcardFlipped ? 'revealed' : ''}`}><span className="flashcard-count">CARD {flashcardIndex + 1} OF 3</span><strong lang="ti">{[{ fidel: 'ሰላም', latin: 'selam', meaning: 'Hello · peace' }, { fidel: 'ማይ', latin: 'may', meaning: 'Water' }, { fidel: 'ቤት', latin: 'bet', meaning: 'House · home' }][flashcardIndex].fidel}</strong><span>{flashcardFlipped ? [{ fidel: 'ሰላም', latin: 'selam', meaning: 'Hello · peace' }, { fidel: 'ማይ', latin: 'may', meaning: 'Water' }, { fidel: 'ቤት', latin: 'bet', meaning: 'House · home' }][flashcardIndex].meaning : 'Tap to reveal the meaning'}</span><small>{flashcardFlipped ? [{ fidel: 'ሰላም', latin: 'selam', meaning: 'Hello · peace' }, { fidel: 'ማይ', latin: 'may', meaning: 'Water' }, { fidel: 'ቤት', latin: 'bet', meaning: 'House · home' }][flashcardIndex].latin : 'WORD CARD'}</small></div><h2 id="modal-title">{flashcardFlipped ? 'Nice work. Let it settle.' : 'What does this word mean?'}</h2><p className="modal-copy">Take your time. This is a small sample deck for exploring the flashcard interaction.</p><div className="modal-actions"><button className="secondary-button" onClick={() => { setFlashcardFlipped(false); setFlashcardIndex((flashcardIndex + 2) % 3) }}>← Previous</button>{!flashcardFlipped ? <button className="primary-button" onClick={() => setFlashcardFlipped(true)}>Reveal meaning</button> : <button className="primary-button" onClick={() => flashcardIndex < 2 ? (setFlashcardIndex(flashcardIndex + 1), setFlashcardFlipped(false)) : finishLesson()}>{flashcardIndex < 2 ? 'Next card →' : 'Finish review ✓'}</button>}</div></>}
          {modal === 'speak' && <><span className="eyebrow">SPEAK · EVERYDAY TIGRINYA</span><div className="phrase-display modal-phrase"><strong lang="ti">ሰላም</strong><span>selam</span></div><h2 id="modal-title">A greeting with a little warmth.</h2><p className="modal-copy">ሰላም can mean both “hello” and “peace.” It’s a friendly way to begin a conversation. Tigrinya pronunciation varies by speaker and region.</p><div className="modal-tip"><span>◖</span><p>Audio preview uses your device’s synthetic speech, when available. It is not a native-speaker recording or a dialect model.</p></div><div className="modal-actions"><button className="secondary-button" onClick={() => setModal(null)}>Close</button><button className="primary-button" onClick={speakGreeting}>▶ &nbsp; Play preview</button></div></>}
        </section>
      </div>}
    </div>
  )
}

export default App
