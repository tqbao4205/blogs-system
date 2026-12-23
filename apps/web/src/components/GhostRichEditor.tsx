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
  const [uploading, setUploading] = useState(false);

  const uploadAndInsertImage = async (file: File) => {
    setUploading(true);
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

  // Sync external content when loading an existing post or restoring a revision
  useEffect(() => {
    if (editor && content !== editor.getHTML()) {
      editor.commands.setContent(content || '', { emitUpdate: false });
    }
  }, [content, editor]);

  if (!editor) {
    return null;
  }

  const btnClass = (active: boolean) =>
    `flex h-8 w-8 items-center justify-center rounded-md transition ${
      active
        ? 'bg-[#15171A] text-white'
        : 'text-[#626D79] hover:bg-[#F2F4F7] hover:text-[#15171A]'
    }`;

  return (
    <div className="ghost-editor">
      {/* Minimal Ghost-style formatting toolbar */}
      <div className="sticky top-0 z-10 mb-5 flex flex-wrap items-center gap-1 rounded-lg border border-[#E5EFF5] bg-white/95 p-1.5 backdrop-blur-sm">
        <button
          type="button"
          onClick={() => editor.chain().focus().toggleHeading({ level: 2 }).run()}
          className={btnClass(editor.isActive('heading', { level: 2 }))}
          title="Heading 2"
        >
          <Heading2 className="h-4 w-4" />
        </button>
        <button
          type="button"
          onClick={() => editor.chain().focus().toggleHeading({ level: 3 }).run()}
          className={btnClass(editor.isActive('heading', { level: 3 }))}
          title="Heading 3"
        >
          <Heading3 className="h-4 w-4" />
        </button>

        <div className="mx-1 h-5 w-px bg-[#E5EFF5]" />

        <button
          type="button"
          onClick={() => editor.chain().focus().toggleBold().run()}
          className={btnClass(editor.isActive('bold'))}
          title="Bold"
        >
          <Bold className="h-4 w-4" />
        </button>
        <button
          type="button"
          onClick={() => editor.chain().focus().toggleItalic().run()}
          className={btnClass(editor.isActive('italic'))}
          title="Italic"
        >
          <Italic className="h-4 w-4" />
        </button>
        <button
          type="button"
          onClick={() => editor.chain().focus().toggleBlockquote().run()}
          className={btnClass(editor.isActive('blockquote'))}
          title="Quote"
        >
          <Quote className="h-4 w-4" />
        </button>

        <div className="mx-1 h-5 w-px bg-[#E5EFF5]" />

        <button
          type="button"
          onClick={() => editor.chain().focus().toggleBulletList().run()}
          className={btnClass(editor.isActive('bulletList'))}
          title="Bullet list"
        >
          <List className="h-4 w-4" />
        </button>
        <button
          type="button"
          onClick={() => editor.chain().focus().toggleOrderedList().run()}
          className={btnClass(editor.isActive('orderedList'))}
          title="Numbered list"
        >
          <ListOrdered className="h-4 w-4" />
        </button>
        <button
          type="button"
          onClick={() => editor.chain().focus().toggleCodeBlock().run()}
          className={btnClass(editor.isActive('codeBlock'))}
          title="Code block"
        >
          <Code className="h-4 w-4" />
        </button>

        <div className="mx-1 h-5 w-px bg-[#E5EFF5]" />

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
        <button
          type="button"
          onClick={() => fileInputRef.current?.click()}
          disabled={uploading}
          className="inline-flex h-8 items-center gap-1.5 rounded-md px-2.5 text-xs font-medium text-[#626D79] transition hover:bg-[#F2F4F7] hover:text-[#15171A] disabled:opacity-50"
          title="Insert image"
        >
          <ImagePlus className="h-4 w-4" />
          {uploading ? 'Uploading...' : 'Image'}
        </button>
      </div>

      {/* Real WYSIWYG editing surface — uploaded images render as <img> immediately */}
      <EditorContent editor={editor} />
    </div>
  );
}
