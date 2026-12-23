import { useEffect, useRef, useState } from 'react';
import { EditorContent, useEditor } from '@tiptap/react';
import StarterKit from '@tiptap/starter-kit';
import Image from '@tiptap/extension-image';
import Placeholder from '@tiptap/extension-placeholder';
import Link from '@tiptap/extension-link';
import Underline from '@tiptap/extension-underline';
import { TextStyle } from '@tiptap/extension-text-style';
import Color from '@tiptap/extension-color';
import Highlight from '@tiptap/extension-highlight';
import TextAlign from '@tiptap/extension-text-align';
import {
  AlignCenter,
  AlignLeft,
  AlignRight,
  Bold,
  Code,
  Heading2,
  Heading3,
  Highlighter,
  ImagePlus,
  Italic,
  Link2,
  List,
  ListOrdered,
  Minus,
  MousePointerClick,
  Plus,
  Quote,
  Redo2,
  Strikethrough,
  Underline as UnderlineIcon,
  Undo2,
} from 'lucide-react';
import { uploadMedia } from '../lib/postApi';

interface GhostRichEditorProps {
  content: string;
  postId?: string | null;
  onChange: (html: string, plainText: string) => void;
  onError?: (message: string) => void;
  onSuccess?: (message: string) => void;
}

export function GhostRichEditor({
  content,
  postId,
  onChange,
  onError,
  onSuccess,
}: GhostRichEditorProps) {
  const fileInputRef = useRef<HTMLInputElement>(null);
  const editorWrapRef = useRef<HTMLDivElement>(null);
  const [uploading, setUploading] = useState(false);
  const [plusMenuOpen, setPlusMenuOpen] = useState(false);
  const [plusTop, setPlusTop] = useState(4);
  const [showPlus, setShowPlus] = useState(true);
  const [linkBarOpen, setLinkBarOpen] = useState(false);
  const [linkUrl, setLinkUrl] = useState('');
  const [linkText, setLinkText] = useState('');
  const [linkPos, setLinkPos] = useState<{ top: number; left: number }>({ top: 120, left: 120 });
  const [imgBarOpen, setImgBarOpen] = useState(false);
  const [imgUrl, setImgUrl] = useState('');
  const [imgAlt, setImgAlt] = useState('');
  const [imgPos, setImgPos] = useState<{ top: number; left: number }>({ top: 120, left: 120 });
  const [btnBarOpen, setBtnBarOpen] = useState(false);
  const [btnLabel, setBtnLabel] = useState('');
  const [btnUrl, setBtnUrl] = useState('');
  const [btnPos, setBtnPos] = useState<{ top: number; left: number }>({ top: 120, left: 120 });
  const savedSelectionRef = useRef<{ from: number; to: number } | null>(null);

  const uploadAndInsertImage = async (file: File) => {
    setUploading(true);
    setPlusMenuOpen(false);
    try {
      const uploaded = await uploadMedia(file, file.name, postId);
      editor?.chain().focus().setImage({ src: uploaded.url, alt: file.name }).run();
      onSuccess?.('Image uploaded and inserted.');
    } catch {
      onError?.('Image upload failed (max 5MB, JPEG/PNG/WebP/GIF/AVIF).');
    } finally {
      setUploading(false);
    }
  };

  const editor = useEditor({
    extensions: [
      StarterKit,
      Underline,
      TextStyle,
      Color,
      Highlight.configure({ multicolor: true }),
      TextAlign.configure({ types: ['heading', 'paragraph'] }),
      Image.configure({ inline: false, allowBase64: false }),
      Link.configure({ openOnClick: false }),
      Placeholder.configure({ placeholder: 'Begin writing your post...' }),
    ],
    content,
    onUpdate: ({ editor: e }) => {
      onChange(e.getHTML(), e.getText());
      updatePlusPosition(e);
      const text = e.state.selection.$from.parent.textContent;
      if (text === '/') {
        setPlusMenuOpen(true);
      }
    },
    onSelectionUpdate: ({ editor: e }) => {
      updatePlusPosition(e);
    },
    editorProps: {
      handlePaste: (view, event) => {
        const items = Array.from(event.clipboardData?.items ?? []);
        const imageItem = items.find((item) => item.type.startsWith('image/'));
        if (imageItem) {
          const file = imageItem.getAsFile();
          if (file) {
            event.preventDefault();
            void uploadAndInsertImage(file);
            return true;
          }
        }
        // Smart paste: pasting a URL over selected text turns it into a link instantly
        const pastedText = event.clipboardData?.getData('text/plain')?.trim() ?? '';
        const { from, to } = view.state.selection;
        if (from !== to && /^https?:\/\/\S+$/i.test(pastedText)) {
          event.preventDefault();
          editor?.chain().focus().extendMarkRange('link').setLink({ href: pastedText }).run();
          return true;
        }
        return false;
      },
      handleDrop: (_view, event) => {
        const file = Array.from(event.dataTransfer?.files ?? []).find((f) =>
          f.type.startsWith('image/')
        );
        if (!file) return false;
        event.preventDefault();
        void uploadAndInsertImage(file);
        return true;
      },
    },
  });

  const updatePlusPosition = (e: NonNullable<typeof editor>) => {
    if (!editorWrapRef.current) return;
    const { selection } = e.state;
    const isEmptyLine =
      selection.$from.parent.isTextblock && selection.$from.parent.content.size === 0;
    setShowPlus(isEmptyLine);
    if (!isEmptyLine) {
      setPlusMenuOpen(false);
      return;
    }
    try {
      const coords = e.view.coordsAtPos(selection.from);
      const rect = editorWrapRef.current.getBoundingClientRect();
      setPlusTop(Math.max(0, coords.top - rect.top - 4));
    } catch {
      // ignore transient coordinate errors
    }
  };

  useEffect(() => {
    if (editor && content !== editor.getHTML()) {
      editor.commands.setContent(content || '', { emitUpdate: false });
    }
  }, [content, editor]);

  // Close any floating popover with Escape key
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        setLinkBarOpen(false);
        setImgBarOpen(false);
        setBtnBarOpen(false);
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, []);

  if (!editor) {
    return null;
  }

  const openImagePopover = () => {
    const sel = { from: editor.state.selection.from, to: editor.state.selection.to };
    savedSelectionRef.current = sel;
    try {
      const coords = editor.view.coordsAtPos(sel.from);
      setImgPos({
        top: Math.min(window.innerHeight - 160, coords.bottom + 8),
        left: Math.min(window.innerWidth - 340, Math.max(16, coords.left)),
      });
    } catch {
      // keep default position
    }
    setLinkBarOpen(false);
    setBtnBarOpen(false);
    setImgBarOpen((v) => !v);
  };

  const insertImageByUrl = (e: React.FormEvent) => {
    e.preventDefault();
    const trimmed = imgUrl.trim();
    if (!trimmed) return;
    const src = /^https?:\/\//i.test(trimmed) ? trimmed : `https://${trimmed}`;
    const chain = editor.chain().focus();
    if (savedSelectionRef.current) chain.setTextSelection(savedSelectionRef.current);
    chain.setImage({ src, alt: imgAlt.trim() || 'Image' }).run();
    setImgUrl('');
    setImgAlt('');
    setImgBarOpen(false);
  };

  const openButtonPopover = () => {
    const sel = { from: editor.state.selection.from, to: editor.state.selection.to };
    savedSelectionRef.current = sel;
    try {
      const coords = editor.view.coordsAtPos(sel.from);
      setBtnPos({
        top: Math.min(window.innerHeight - 160, coords.bottom + 8),
        left: Math.min(window.innerWidth - 340, Math.max(16, coords.left)),
      });
    } catch {
      // keep default position
    }
    setLinkBarOpen(false);
    setImgBarOpen(false);
    setBtnBarOpen((v) => !v);
  };

  const insertCtaButton = (e: React.FormEvent) => {
    e.preventDefault();
    const label = btnLabel.trim() || 'Click here';
    const rawUrl = btnUrl.trim() || 'https://';
    const href = /^https?:\/\//i.test(rawUrl) ? rawUrl : `https://${rawUrl}`;
    const chain = editor.chain().focus();
    if (savedSelectionRef.current) chain.setTextSelection(savedSelectionRef.current);
    chain.insertContent(`<p><a href="${href}" class="ghost-btn">${label}</a></p>`).run();
    setBtnLabel('');
    setBtnUrl('');
    setBtnBarOpen(false);
  };

  const btn = (active: boolean) =>
    `flex h-7 w-7 items-center justify-center rounded transition ${
      active
        ? 'bg-[#15171A] text-white'
        : 'text-[#626D79] hover:bg-[#F2F4F7] hover:text-[#15171A]'
    }`;

  const handleSetLink = () => {
    const sel = {
      from: editor.state.selection.from,
      to: editor.state.selection.to,
    };
    savedSelectionRef.current = sel;
    try {
      const coords = editor.view.coordsAtPos(sel.from);
      setLinkPos({
        top: Math.min(window.innerHeight - 60, coords.bottom + 8),
        left: Math.min(window.innerWidth - 340, Math.max(16, coords.left)),
      });
    } catch {
      // keep default position
    }
    const prev = (editor.getAttributes('link').href as string | undefined) ?? '';
    const selectedText = editor.state.doc.textBetween(sel.from, sel.to, ' ');
    setLinkUrl(prev);
    setLinkText(selectedText);
    setImgBarOpen(false);
    setBtnBarOpen(false);
    setLinkBarOpen((v) => !v);
  };

  const applyLink = (e: React.FormEvent) => {
    e.preventDefault();
    const trimmed = linkUrl.trim();
    const label = linkText.trim() || trimmed;
    const sel = savedSelectionRef.current;
    if (!trimmed) {
      const chain = editor.chain().focus();
      if (sel) chain.setTextSelection(sel);
      chain.extendMarkRange('link').unsetLink().run();
      setLinkBarOpen(false);
      return;
    }
    const href = /^https?:\/\//i.test(trimmed) ? trimmed : `https://${trimmed}`;
    const chain = editor.chain().focus();
    if (sel) chain.setTextSelection(sel);
    if (!sel || sel.from === sel.to || linkText.trim()) {
      chain.insertContent(`<a href="${href}">${label}</a>`).run();
    } else {
      chain.extendMarkRange('link').setLink({ href }).run();
    }
    setLinkUrl('');
    setLinkText('');
    setLinkBarOpen(false);
  };

  const runAndClose = (fn: () => void) => {
    const parentText = editor.state.selection.$from.parent.textContent;
    if (parentText === '/') {
      const { from } = editor.state.selection;
      editor.chain().focus().deleteRange({ from: from - 1, to: from }).run();
    }
    fn();
    setPlusMenuOpen(false);
  };

  const cardItems = [
    { label: uploading ? 'Uploading...' : 'Image', desc: 'Upload from computer', icon: ImagePlus, action: () => fileInputRef.current?.click() },
    { label: 'Heading 2', desc: 'Large section heading', icon: Heading2, action: () => runAndClose(() => editor.chain().focus().toggleHeading({ level: 2 }).run()) },
    { label: 'Heading 3', desc: 'Medium subsection heading', icon: Heading3, action: () => runAndClose(() => editor.chain().focus().toggleHeading({ level: 3 }).run()) },
    { label: 'Divider', desc: 'Horizontal rule', icon: Minus, action: () => runAndClose(() => editor.chain().focus().setHorizontalRule().run()) },
    { label: 'Quote', desc: 'Highlight a quote', icon: Quote, action: () => runAndClose(() => editor.chain().focus().toggleBlockquote().run()) },
    { label: 'Bullet list', desc: 'Unordered list', icon: List, action: () => runAndClose(() => editor.chain().focus().toggleBulletList().run()) },
    { label: 'Numbered list', desc: 'Ordered list', icon: ListOrdered, action: () => runAndClose(() => editor.chain().focus().toggleOrderedList().run()) },
    { label: 'Code block', desc: 'Code snippet block', icon: Code, action: () => runAndClose(() => editor.chain().focus().toggleCodeBlock().run()) },
  ];

  const currentBlock = editor.isActive('heading', { level: 2 })
    ? 'h2'
    : editor.isActive('heading', { level: 3 })
      ? 'h3'
      : 'p';

  return (
    <div className="ghost-editor">
      <input
        ref={fileInputRef}
        type="file"
        accept="image/jpeg,image/png,image/webp,image/gif,image/avif"
        className="hidden"
        onChange={(e) => {
          const file = e.target.files?.[0];
          if (file) void uploadAndInsertImage(file);
          e.target.value = '';
        }}
      />

      {/* Full-featured clean formatting toolbar aligned flush with title */}
      <div className="sticky top-0 z-10 mb-5 flex flex-wrap items-center gap-0.5 rounded-lg border border-[#E5EFF5] bg-white/95 px-2 py-1.5 backdrop-blur-sm">
        <select
          value={currentBlock}
          onChange={(e) => {
            const val = e.target.value;
            if (val === 'h2') editor.chain().focus().toggleHeading({ level: 2 }).run();
            else if (val === 'h3') editor.chain().focus().toggleHeading({ level: 3 }).run();
            else editor.chain().focus().setParagraph().run();
          }}
          className="mr-1 h-7 rounded border border-[#E5EFF5] bg-white px-2 text-xs font-medium text-[#15171A] outline-none"
          title="Text style"
        >
          <option value="p">Normal</option>
          <option value="h2">Heading 2</option>
          <option value="h3">Heading 3</option>
        </select>

        <button type="button" onClick={() => editor.chain().focus().toggleBold().run()} className={btn(editor.isActive('bold'))} title="Bold"><Bold className="h-3.5 w-3.5" /></button>
        <button type="button" onClick={() => editor.chain().focus().toggleItalic().run()} className={btn(editor.isActive('italic'))} title="Italic"><Italic className="h-3.5 w-3.5" /></button>
        <button type="button" onClick={() => editor.chain().focus().toggleUnderline().run()} className={btn(editor.isActive('underline'))} title="Underline"><UnderlineIcon className="h-3.5 w-3.5" /></button>
        <button type="button" onClick={() => editor.chain().focus().toggleStrike().run()} className={btn(editor.isActive('strike'))} title="Strikethrough"><Strikethrough className="h-3.5 w-3.5" /></button>

        <div className="mx-1 h-4 w-px bg-[#E5EFF5]" />

        <label className="flex h-7 w-7 cursor-pointer items-center justify-center rounded text-[#626D79] hover:bg-[#F2F4F7]" title="Text color">
          <span className="text-xs font-bold underline decoration-2" style={{ textDecorationColor: (editor.getAttributes('textStyle').color as string) || '#15171A' }}>A</span>
          <input
            type="color"
            className="sr-only"
            onChange={(e) => editor.chain().focus().setColor(e.target.value).run()}
          />
        </label>
        <button type="button" onClick={() => editor.chain().focus().toggleHighlight({ color: '#FFF3A3' }).run()} className={btn(editor.isActive('highlight'))} title="Highlight"><Highlighter className="h-3.5 w-3.5" /></button>

        <div className="mx-1 h-4 w-px bg-[#E5EFF5]" />

        <button type="button" onClick={() => editor.chain().focus().setTextAlign('left').run()} className={btn(editor.isActive({ textAlign: 'left' }))} title="Align left"><AlignLeft className="h-3.5 w-3.5" /></button>
        <button type="button" onClick={() => editor.chain().focus().setTextAlign('center').run()} className={btn(editor.isActive({ textAlign: 'center' }))} title="Align center"><AlignCenter className="h-3.5 w-3.5" /></button>
        <button type="button" onClick={() => editor.chain().focus().setTextAlign('right').run()} className={btn(editor.isActive({ textAlign: 'right' }))} title="Align right"><AlignRight className="h-3.5 w-3.5" /></button>

        <div className="mx-1 h-4 w-px bg-[#E5EFF5]" />

        <button type="button" onClick={() => editor.chain().focus().toggleBulletList().run()} className={btn(editor.isActive('bulletList'))} title="Bullet list"><List className="h-3.5 w-3.5" /></button>
        <button type="button" onClick={() => editor.chain().focus().toggleOrderedList().run()} className={btn(editor.isActive('orderedList'))} title="Numbered list"><ListOrdered className="h-3.5 w-3.5" /></button>
        <button type="button" onClick={() => editor.chain().focus().toggleBlockquote().run()} className={btn(editor.isActive('blockquote'))} title="Quote"><Quote className="h-3.5 w-3.5" /></button>
        <button type="button" onClick={() => editor.chain().focus().toggleCodeBlock().run()} className={btn(editor.isActive('codeBlock'))} title="Code block"><Code className="h-3.5 w-3.5" /></button>
        <button type="button" onClick={handleSetLink} className={btn(editor.isActive('link'))} title="Link"><Link2 className="h-3.5 w-3.5" /></button>
        <button type="button" onClick={openImagePopover} disabled={uploading} className={btn(imgBarOpen)} title="Insert image"><ImagePlus className="h-3.5 w-3.5" /></button>
        <button type="button" onClick={openButtonPopover} className={btn(btnBarOpen)} title="Insert button"><MousePointerClick className="h-3.5 w-3.5" /></button>

        <div className="mx-1 h-4 w-px bg-[#E5EFF5]" />

        <button type="button" onClick={() => editor.chain().focus().undo().run()} disabled={!editor.can().undo()} className="flex h-7 w-7 items-center justify-center rounded text-[#626D79] hover:bg-[#F2F4F7] disabled:opacity-30" title="Undo"><Undo2 className="h-3.5 w-3.5" /></button>
        <button type="button" onClick={() => editor.chain().focus().redo().run()} disabled={!editor.can().redo()} className="flex h-7 w-7 items-center justify-center rounded text-[#626D79] hover:bg-[#F2F4F7] disabled:opacity-30" title="Redo"><Redo2 className="h-3.5 w-3.5" /></button>
      </div>

      {/* Floating link popover positioned right under the cursor */}
      {linkBarOpen && (
        <form
          onSubmit={applyLink}
          style={{ top: linkPos.top, left: linkPos.left }}
          className="fixed z-40 flex w-80 flex-col gap-2 rounded-lg border border-[#E5EFF5] bg-white p-2.5 shadow-xl"
        >
          <input
            type="text"
            value={linkUrl}
            onChange={(e) => setLinkUrl(e.target.value)}
            placeholder="https://example.com"
            autoFocus
            className="h-8 w-full rounded-md border border-[#DDE1E5] bg-white px-2.5 text-xs text-[#15171A] outline-none focus:border-[#15171A]"
          />
          <input
            type="text"
            value={linkText}
            onChange={(e) => setLinkText(e.target.value)}
            placeholder="Display text (optional, e.g. Admin App)"
            className="h-8 w-full rounded-md border border-[#DDE1E5] bg-white px-2.5 text-xs text-[#15171A] outline-none focus:border-[#15171A]"
          />
          <div className="flex items-center justify-end gap-1.5">
            <button
              type="button"
              onClick={() => {
                editor.chain().focus().extendMarkRange('link').unsetLink().run();
                setLinkBarOpen(false);
              }}
              className="h-7 rounded-md px-2.5 text-xs font-medium text-[#626D79] hover:bg-[#F2F4F7]"
            >
              Remove
            </button>
            <button
              type="submit"
              className="h-7 rounded-md bg-[#15171A] px-3 text-xs font-semibold text-white hover:bg-[#2A2E33]"
            >
              Apply
            </button>
          </div>
        </form>
      )}

      {/* Floating Image popover (Upload from computer OR paste URL + Alt text) */}
      {imgBarOpen && (
        <form
          onSubmit={insertImageByUrl}
          style={{ top: imgPos.top, left: imgPos.left }}
          className="fixed z-40 flex w-80 flex-col gap-2 rounded-lg border border-[#E5EFF5] bg-white p-2.5 shadow-xl"
        >
          <button
            type="button"
            onClick={() => {
              setImgBarOpen(false);
              fileInputRef.current?.click();
            }}
            disabled={uploading}
            className="inline-flex h-8 w-full items-center justify-center gap-1.5 rounded-md border border-dashed border-[#C5D2D9] bg-[#F9FAFB] text-xs font-semibold text-[#15171A] transition hover:border-[#15171A] hover:bg-[#F2F4F7]"
          >
            <ImagePlus className="h-3.5 w-3.5" />
            {uploading ? 'Uploading...' : 'Upload from computer'}
          </button>
          <div className="text-center text-[10px] font-medium uppercase tracking-wider text-[#9CA3AF]">
            or paste URL
          </div>
          <input
            type="text"
            value={imgUrl}
            onChange={(e) => setImgUrl(e.target.value)}
            placeholder="https://example.com/photo.jpg"
            className="h-8 w-full rounded-md border border-[#DDE1E5] bg-white px-2.5 text-xs text-[#15171A] outline-none focus:border-[#15171A]"
          />
          <input
            type="text"
            value={imgAlt}
            onChange={(e) => setImgAlt(e.target.value)}
            placeholder="Alt text (optional)"
            className="h-8 w-full rounded-md border border-[#DDE1E5] bg-white px-2.5 text-xs text-[#15171A] outline-none focus:border-[#15171A]"
          />
          <div className="flex items-center justify-end gap-1.5">
            <button
              type="button"
              onClick={() => setImgBarOpen(false)}
              className="h-7 rounded-md px-2.5 text-xs font-medium text-[#626D79] hover:bg-[#F2F4F7]"
            >
              Cancel
            </button>
            <button
              type="submit"
              className="h-7 rounded-md bg-[#15171A] px-3 text-xs font-semibold text-white hover:bg-[#2A2E33]"
            >
              Insert
            </button>
          </div>
        </form>
      )}

      {/* Floating CTA Button popover */}
      {btnBarOpen && (
        <form
          onSubmit={insertCtaButton}
          style={{ top: btnPos.top, left: btnPos.left }}
          className="fixed z-40 flex w-80 flex-col gap-2 rounded-lg border border-[#E5EFF5] bg-white p-2.5 shadow-xl"
        >
          <input
            type="text"
            value={btnLabel}
            onChange={(e) => setBtnLabel(e.target.value)}
            placeholder="Button text (e.g. Read more)"
            autoFocus
            className="h-8 w-full rounded-md border border-[#DDE1E5] bg-white px-2.5 text-xs text-[#15171A] outline-none focus:border-[#15171A]"
          />
          <input
            type="text"
            value={btnUrl}
            onChange={(e) => setBtnUrl(e.target.value)}
            placeholder="https://example.com"
            className="h-8 w-full rounded-md border border-[#DDE1E5] bg-white px-2.5 text-xs text-[#15171A] outline-none focus:border-[#15171A]"
          />
          <div className="flex items-center justify-end gap-1.5">
            <button
              type="button"
              onClick={() => setBtnBarOpen(false)}
              className="h-7 rounded-md px-2.5 text-xs font-medium text-[#626D79] hover:bg-[#F2F4F7]"
            >
              Cancel
            </button>
            <button
              type="submit"
              className="h-7 rounded-md bg-[#15171A] px-3 text-xs font-semibold text-white hover:bg-[#2A2E33]"
            >
              Insert button
            </button>
          </div>
        </form>
      )}

      {/* Body text aligned flush with Post title */}
      <div className="relative">
        <EditorContent editor={editor} />
      </div>
    </div>
  );
}
