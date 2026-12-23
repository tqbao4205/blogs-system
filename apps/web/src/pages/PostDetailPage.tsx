import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { ArrowLeft } from 'lucide-react';
import { api, type ApiResponse } from '../lib/api';
import type { PostDetail } from '../lib/postApi';

export function PostDetailPage() {
  const { slug } = useParams<{ slug: string }>();
  const [post, setPost] = useState<PostDetail | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!slug) return;
    setLoading(true);
    api
      .get<ApiResponse<PostDetail>>(`/posts/${slug}`)
      .then((res) => setPost(res.data.data))
      .catch(() => setPost(null))
      .finally(() => setLoading(false));
  }, [slug]);

  return (
    <div className="min-h-screen bg-white text-[#15171A]">
      <header className="border-b border-[#E5EFF5]">
        <div className="mx-auto flex h-16 max-w-4xl items-center justify-between px-6">
          <Link to="/" className="inline-flex items-center gap-1.5 text-sm font-medium text-[#626D79] hover:text-[#15171A]">
            <ArrowLeft className="h-4 w-4" />
            All stories
          </Link>
          <Link to="/" className="text-base font-bold tracking-tight">
            Blogs System
          </Link>
        </div>
      </header>

      <main className="mx-auto max-w-3xl px-6 py-12">
        {loading ? (
          <div className="py-20 text-center text-sm text-[#7C8B9A]">Loading article...</div>
        ) : !post ? (
          <div className="py-24 text-center">
            <h1 className="text-2xl font-bold">Post not found</h1>
            <p className="mt-2 text-sm text-[#7C8B9A]">This article may have been unpublished or removed.</p>
            <Link to="/" className="mt-6 inline-block rounded-full bg-[#15171A] px-5 py-2 text-sm font-semibold text-white">
              Back to home
            </Link>
          </div>
        ) : (
          <article>
            <h1 className="text-4xl font-bold leading-tight tracking-tight">{post.title}</h1>
            {post.excerpt && (
              <p className="mt-4 text-xl leading-relaxed text-[#54666D]">{post.excerpt}</p>
            )}
            <p className="mt-5 text-xs text-[#7C8B9A]">
              {post.readingTimeMin} min read
              {post.publishedAt && ` · Published ${new Date(post.publishedAt).toLocaleDateString()}`}
            </p>
            {post.coverImageUrl && (
              <img
                src={post.coverImageUrl}
                alt={post.title}
                className="my-8 w-full rounded-xl object-cover"
              />
            )}
            <div
              className="ghost-content mt-8"
              dangerouslySetInnerHTML={{ __html: post.contentHtml }}
            />
          </article>
        )}
      </main>

      <footer className="mt-16 border-t border-[#E5EFF5] py-8">
        <div className="mx-auto flex max-w-4xl items-center justify-between px-6 text-xs text-[#7C8B9A]">
          <span>© {new Date().getFullYear()} Blogs System</span>
          <Link to="/" className="hover:text-[#15171A]">All stories</Link>
        </div>
      </footer>
    </div>
  );
}
