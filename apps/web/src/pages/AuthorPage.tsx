import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { api, ApiResponse } from '../lib/api';
import { Card } from '../components/ui';

interface PublicAuthor {
  displayName: string;
  slug: string;
  bio: string | null;
  avatarUrl: string | null;
  socialLinks: Record<string, string>;
}

export function AuthorPage() {
  const { slug } = useParams();
  const [author, setAuthor] = useState<PublicAuthor | null>(null);
  const [notFound, setNotFound] = useState(false);

  useEffect(() => {
    api.get<ApiResponse<PublicAuthor>>(`/authors/${slug}`)
      .then((res) => setAuthor(res.data.data))
      .catch(() => setNotFound(true));
  }, [slug]);

  if (notFound) {
    return (
      <div className="mx-auto max-w-xl px-4 py-20 text-center">
        <Card>
          <h1 className="text-xl font-bold">Author not found</h1>
          <p className="mt-2 text-sm text-ghost-muted">No active author matches @{slug}.</p>
        </Card>
      </div>
    );
  }

  if (!author) return null;

  return (
    <div className="mx-auto max-w-2xl px-4 py-16">
      <Card className="flex flex-col items-center space-y-4 text-center py-10">
        <img
          src={author.avatarUrl || `https://ui-avatars.com/api/?name=${encodeURIComponent(author.displayName)}&size=128`}
          alt={author.displayName}
          className="h-24 w-24 rounded-full border border-ghost-border object-cover"
        />
        <div>
          <h1 className="text-3xl font-bold tracking-tight">{author.displayName}</h1>
          <p className="text-sm text-ghost-muted">@{author.slug}</p>
        </div>
        {author.bio && <p className="max-w-lg text-sm leading-relaxed text-gray-700">{author.bio}</p>}
        {Object.keys(author.socialLinks || {}).length > 0 && (
          <div className="flex flex-wrap justify-center gap-4 pt-2 text-sm">
            {Object.entries(author.socialLinks).map(([label, url]) => (
              <a key={label} href={url} target="_blank" rel="noreferrer" className="text-ghost-muted hover:text-ghost-ink capitalize">
                {label}
              </a>
            ))}
          </div>
        )}
      </Card>
    </div>
  );
}
