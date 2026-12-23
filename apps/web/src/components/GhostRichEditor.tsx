import { useEffect, useRef, useState } from 'react';
import { EditorContent, useEditor } from '@tiptap/react';
import StarterKit from '@tiptap/starter-kit';
import Image from '@tiptap/extension-image';
import Placeholder from '@tiptap/extension-placeholder';
import Link from '@tiptap/extension-link';
import {
  Bold,
  Code,
  Heading2,
  Heading3,
  ImagePlus,
  Italic,
  List,
  ListOrdered,
  Minus,
  Plus,
  Quote,
} from 'lucide-react';
import { uploadMedia } from '../lib/postApi';

interface GhostRichEditorProps {
  content: string;
  onChange: (html: string, plainText: string) => void;
  onError?: (message: string) => void;
  onSuccess?: (message: string) => void;
}

export function GhostRichEditor({
  content,
  onChange,
  onError,
  onSuccess,
}: GhostRichEditorProps) {
  const fileInputRef = useRef<HTMLInputElement>(null);
  const containerRef = useRef<HTMLDivElement>(null);
  const [uploading, setUploading] = useState(false);
  const [plusMenuOpen, setPlusMenuOpen] = useState(false);
  const [plusTop, setPlusTop] = useState(4);
  const [showPlus, setShowPlus] = useState(true);

  const uploadAndInsertImage = async (file: File) => {
    setUploading(true);
    setPlusMenuOpen(false);
    try {
      const uploaded = await uploadMedia(file, file.name);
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
      Image.configure({
        inline: false,
        allowBase64: false,
      }),
      Link.configure({
        openOnClick: false,
      }),
      Placeholder.configure({
        placeholder: 'Begin writing your post...',
      }),
    ],
    content,
    onUpdate: ({ editor: e }) => {
      onChange(e.getHTML(), e.getText());
      updatePlusPosition(e);
    },
    onSelectionUpdate: ({ editor: e }) => {
      updatePlusPosition(e);
    },
    editorProps: {
      handlePaste: (_view, event) => {
        const items = Array.from(event.clipboardData?.items ?? []);
        const imageItem = items.find((item) => item.type.startsWith('image/'));
        if (!imageItem) return false;
        const file = imageItem.getAsFile();
        if (!file) return false;
        event.preventDefault();
        void uploadAndInsertImage(file);
        return true;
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
    if (!containerRef.current) return;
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
      const rect = containerRef.current.getBoundingClientRect();
      setPlusTop(Math.max(0, coords.top - rect.top - 4));
    } catch {
      // ignore transient selection coordinate errors
    }
  };

  useEffect(() => {
    if (editor && content !== editor.getHTML()) {
      editor.commands.setContent(content || '', { emitUpdate: false });
    }
  }, [content, editor]);

  if (!editor) {
    return null;
  }

  const runAndClose = (fn: () => void) => {
    fn();
    setPlusMenuOpen(false);
  };

  const cardItems = [
    {
      label: uploading ? 'Uploading...' : 'Image',
      desc: 'Upload image from your computer',
      icon: ImagePlus,
      action: () => fileInputRef.current?.click(),
    },
    {
      label: 'Heading 2',
      desc: 'Large section heading',
      icon: Heading2,
      action: () => runAndClose(() => editor.chain().focus().toggleHeading({ level: 2 }).run()),
    },
    {
      label: 'Heading 3',
      desc: 'Medium subsection heading',
      icon: Heading3,
      action: () => runAndClose(() => editor.chain().focus().toggleHeading({ level: 3 }).run()),
    },
    {
      label: 'Divider',
      desc: 'Insert a horizontal rule',
      icon: Minus,
      action: () => runAndClose(() => editor.chain().focus().setHorizontalRule().run()),
    },
    {
      label: 'Quote',
      desc: 'Highlight a quote',
      icon: Quote,
      action: () => runAndClose(() => editor.chain().focus().toggleBlockquote().run()),
    },
    {
      label: 'Bullet list',
      desc: 'Create an unordered list',
      icon: List,
      action: () => runAndClose(() => editor.chain().focus().toggleBulletList().run()),
    },
    {
      label: 'Numbered list',
      desc: 'Create an ordered list',
      icon: ListOrdered,
      action: () => runAndClose(() => editor.chain().focus().toggleOrderedList().run()),
    },
    {
      label: 'Code block',
      desc: 'Add syntax-ready code block',
      icon: Code,
      action: () => runAndClose(() => editor.chain().focus().toggleCodeBlock().run()),
    },
  ];

  return (
    <div ref={containerRef} className="ghost-editor relative pl-12">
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

      {/* Signature Ghost circular '+' button on empty lines */}
      {showPlus && (
        <div
          className="absolute left-0 z-20 transition-[top] duration-100"
          style={{ top: plusTop }}
        >
          <button
            type="button"
            onClick={() => setPlusMenuOpen((v) => !v)}
            className={`flex h-8 w-8 items-center justify-center rounded-full border transition ${
              plusMenuOpen
                ? 'rotate-45 border-[#15171A] bg-[#15171A] text-white'
                : 'border-[#C5D2D9] bg-white text-[#626D79] hover:border-[#15171A] hover:text-[#15171A]'
            }`}
            aria-label="Add card"
          >
            <Plus className="h-4 w-4" />
          </button>

          {plusMenuOpen && (
            <div className="mt-2 w-64 overflow-hidden rounded-lg border border-[#E5EFF5] bg-white py-1.5 shadow-xl">
              <div className="px-3 py-1 text-[10px] font-semibold uppercase tracking-wider text-[#9CA3AF]">
                Primary
              </div>
              {cardItems.map(({ label, desc, icon: Icon, action }) => (
                <button
                  key={label}
                  type="button"
                  onClick={action}
                  className="flex w-full items-center gap-3 px-3 py-2 text-left transition hover:bg-[#F2F4F7]"
                >
                  <span className="flex h-8 w-8 shrink-0 items-center justify-center rounded-md border border-[#E5EFF5] bg-white text-[#15171A]">
                    <Icon className="h-4 w-4" />
                  </span>
                  <div className="min-w-0">
                    <div className="text-[13px] font-semibold text-[#15171A]">{label}</div>
                    <div className="truncate text-[11px] text-[#7C8B9A]">{desc}</div>
                  </div>
                </button>
              ))}
            </div>
          )}
        </div>
      )}

      {/* Compact quick-format bar when text is active */}
      <div className="mb-3 flex items-center gap-1 opacity-60 transition hover:opacity-100">
        <button
          type="button"
          onClick={() => editor.chain().focus().toggleBold().run()}
          className={`flex h-7 w-7 items-center justify-center rounded ${
            editor.isActive('bold') ? 'bg-[#15171A] text-white' : 'text-[#626D79] hover:bg-[#F2F4F7]'
          }`}
          title="Bold"
        >
          <Bold className="h-3.5 w-3.5" />
        </button>
        <button
          type="button"
          onClick={() => editor.chain().focus().toggleItalic().run()}
          className={`flex h-7 w-7 items-center justify-center rounded ${
            editor.isActive('italic') ? 'bg-[#15171A] text-white' : 'text-[#626D79] hover:bg-[#F2F4F7]'
          }`}
          title="Italic"
        >
          <Italic className="h-3.5 w-3.5" />
        </button>
      </div>

      {/* Real WYSIWYG editing surface */}
      <EditorContent editor={editor} />
    </div>
  );
}
